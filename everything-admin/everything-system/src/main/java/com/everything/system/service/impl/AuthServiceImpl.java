package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.AuthException;
import com.everything.common.exception.ServiceException;
import com.everything.common.security.JwtUtils;
import com.everything.common.security.LoginUser;
import com.everything.common.security.SecurityUtils;
import com.everything.system.entity.Dept;
import com.everything.system.entity.Menu;
import com.everything.system.entity.User;
import com.everything.system.entity.UserRole;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.UserMapper;
import com.everything.system.mapper.UserRoleMapper;
import com.everything.system.service.AuthService;
import com.everything.system.service.CaptchaService;
import com.everything.system.service.ConfigService;
import com.everything.system.service.LogLoginService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final MenuMapper menuMapper;
    private final DeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;
    private final LogLoginService logLoginService;
    private final ConfigService configService;
    private final CaptchaService captchaService;

    private static final String TOKEN_PREFIX = "admin:token:";

    @Override
    @Transactional
    public Map<String, Object> login(String username, String password) {
        return login(username, password, null, null);
    }

    @Override
    @Transactional
    public Map<String, Object> login(String username, String password, String captchaKey, String captchaCode) {
        // 获取请求信息
        HttpServletRequest request = getRequest();
        String ip = getClientIp(request);
        String device = getDeviceInfo(request);

        // 验证码检查（如果启用）
        if (captchaService.isCaptchaEnabled()) {
            if (captchaKey == null || captchaCode == null || !captchaService.verifyCaptcha(captchaKey, captchaCode)) {
                logLoginService.recordLogin(null, username, ip, null, device, 0, "验证码错误");
                throw new AuthException("验证码错误");
            }
        }

        // 检查是否被锁定
        String lockKey = "admin:login:lock:" + username;
        Boolean locked = redisTemplate.hasKey(lockKey);
        if (Boolean.TRUE.equals(locked)) {
            logLoginService.recordLogin(null, username, ip, null, device, 0, "账号已被锁定");
            throw new AuthException("账号已被锁定，请15分钟后再试");
        }

        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));

        if (user == null) {
            logLoginService.recordLogin(null, username, ip, null, device, 0, "用户不存在");
            throw new AuthException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            // 增加登录失败次数
            String failCountKey = "admin:login:fail:count:" + username;
            Long failCount = redisTemplate.opsForValue().increment(failCountKey);
            if (failCount == null) {
                failCount = 1L;
            }
            // 设置失败次数过期时间（30分钟）
            redisTemplate.expire(failCountKey, 30, java.util.concurrent.TimeUnit.MINUTES);

            // 失败次数达到阈值，锁定账号
            if (failCount >= configService.getLoginMaxFailCount()) {
                redisTemplate.opsForValue().set(lockKey, "locked", 15, java.util.concurrent.TimeUnit.MINUTES);
                redisTemplate.delete(failCountKey);
                logLoginService.recordLogin(user.getId(), username, ip, null, device, 0, "密码错误次数过多，账号已被锁定");
                throw new AuthException("密码错误次数过多，账号已被锁定15分钟");
            }

            logLoginService.recordLogin(user.getId(), username, ip, null, device, 0, "密码错误");
            throw new AuthException("用户名或密码错误");
        }

        // 验证状态
        if (user.getStatus() == 0) {
            logLoginService.recordLogin(user.getId(), username, ip, null, device, 0, "账号已被禁用");
            throw new AuthException("账号已被禁用");
        }

        // 登录成功，清除失败次数和锁定状态
        redisTemplate.delete("admin:login:fail:count:" + username);
        redisTemplate.delete(lockKey);

        // 记录成功登录
        logLoginService.recordLogin(user.getId(), username, ip, null, device, 1, null);

        // 查询用户角色
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, user.getId()));
        Set<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toSet());

        // 查询用户权限
        Set<String> permissions = new HashSet<>();
        Set<String> menus = new HashSet<>();
        if (!roleIds.isEmpty()) {
            List<Menu> menuList = menuMapper.selectMenusByRoleIds(roleIds);
            permissions = menuList.stream()
                    .map(Menu::getCode)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            menus = menuList.stream()
                    .map(Menu::getPath)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }

        // 构建登录用户信息
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setNickname(user.getNickname());
        loginUser.setEmail(user.getEmail());
        loginUser.setPhone(user.getPhone());
        loginUser.setAvatar(user.getAvatar());
        loginUser.setDeptId(user.getDeptId());
        loginUser.setRoleIds(roleIds);
        loginUser.setPermissions(permissions);
        loginUser.setMenus(menus);

        // 生成Token
        String token = jwtUtils.generateToken(username);
        loginUser.setToken(token);

        // 踢出该用户的旧会话（单点登录）
        kickOutOldSessions(username, token);

        // 缓存用户信息
        redisTemplate.opsForValue().set(TOKEN_PREFIX + token, loginUser);

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", loginUser);
        return result;
    }

    @Override
    public void logout() {
        // 从SecurityContext获取当前用户
        LoginUser loginUser = getCurrentLoginUser();
        if (loginUser != null && loginUser.getToken() != null) {
            // 删除缓存
            redisTemplate.delete(TOKEN_PREFIX + loginUser.getToken());
        }
    }

    @Override
    public Map<String, Object> getUserInfo() {
        LoginUser loginUser = getCurrentLoginUser();
        if (loginUser == null) {
            throw new AuthException("用户未登录");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userId", loginUser.getUserId());
        result.put("username", loginUser.getUsername());
        result.put("nickname", loginUser.getNickname());
        result.put("email", loginUser.getEmail());
        result.put("phone", loginUser.getPhone());
        result.put("avatar", loginUser.getAvatar());
        // 查询 gender 字段（LoginUser 中未缓存）
        User user = userMapper.selectById(loginUser.getUserId());
        result.put("gender", user != null ? user.getGender() : null);
        result.put("deptId", loginUser.getDeptId());
        // 查询部门名称
        if (loginUser.getDeptId() != null) {
            Dept dept = deptMapper.selectById(loginUser.getDeptId());
            result.put("deptName", dept != null ? dept.getName() : null);
        } else {
            result.put("deptName", null);
        }
        result.put("permissions", new ArrayList<>(loginUser.getPermissions()));
        result.put("menus", new ArrayList<>(loginUser.getMenus()));
        return result;
    }

    @Override
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        LoginUser loginUser = getCurrentLoginUser();
        if (loginUser == null) {
            throw new AuthException("用户未登录");
        }

        // 新旧密码不能相同
        if (oldPassword.equals(newPassword)) {
            throw new ServiceException("新密码不能与旧密码相同");
        }

        // 验证新密码强度
        int minLength = configService.getPasswordMinLength();
        if (!isPasswordStrong(newPassword, minLength)) {
            throw new ServiceException("密码必须包含大小写字母、数字和特殊字符，长度" + minLength + "-20位");
        }

        // 查询用户
        User user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new ServiceException("旧密码错误");
        }

        // 更新密码
        String encodedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encodedPassword);
        userMapper.updateById(user);

        // 清除用户缓存
        if (loginUser.getToken() != null) {
            redisTemplate.delete(TOKEN_PREFIX + loginUser.getToken());
        }
    }

    @Override
    public void updateProfile(String nickname, String email, String phone, String avatar, String gender) {
        LoginUser loginUser = getCurrentLoginUser();
        if (loginUser == null) {
            throw new AuthException("用户未登录");
        }
        User user = userMapper.selectById(loginUser.getUserId());
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        // 邮箱唯一性校验（排除自身）
        if (email != null && !email.isEmpty()) {
            User existing = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getEmail, email)
                    .ne(User::getId, loginUser.getUserId())
                    .eq(User::getDeleted, 0));
            if (existing != null) {
                throw new ServiceException("邮箱已被其他用户使用");
            }
        }

        user.setNickname(nickname);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAvatar(avatar);
        user.setGender(gender);
        userMapper.updateById(user);
        // 更新缓存
        loginUser.setNickname(nickname);
        loginUser.setEmail(email);
        loginUser.setPhone(phone);
        loginUser.setAvatar(avatar);
        try {
            if (loginUser.getToken() != null) {
                redisTemplate.opsForValue().set(TOKEN_PREFIX + loginUser.getToken(), loginUser);
            }
        } catch (Exception e) {
            log.warn("更新缓存失败: {}", e.getMessage());
        }
    }

    private LoginUser getCurrentLoginUser() {
        try {
            org.springframework.security.core.Authentication authentication =
                    org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
                return (LoginUser) authentication.getPrincipal();
            }
        } catch (Exception e) {
            log.error("获取当前登录用户失败", e);
        }
        return null;
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) return null;
        String[] headers = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
        };
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    private String getDeviceInfo(HttpServletRequest request) {
        if (request == null) return "Unknown";
        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "Unknown";
        if (userAgent.contains("Windows")) return "Windows";
        if (userAgent.contains("Mac")) return "Mac";
        if (userAgent.contains("Linux")) return "Linux";
        if (userAgent.contains("iPhone")) return "iPhone";
        if (userAgent.contains("iPad")) return "iPad";
        if (userAgent.contains("Android")) return "Android";
        return "Unknown";
    }

    /**
     * 踢出该用户的旧会话，实现单点登录
     * @param username 用户名
     * @param currentToken 当前的token
     */
    private void kickOutOldSessions(String username, String currentToken) {
        // 使用KEYS获取所有token（生产环境建议用SCAN，但Spring Data Redis的SCAN API有限）
        Set<String> keys = redisTemplate.keys(TOKEN_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            try {
                Object obj = redisTemplate.opsForValue().get(key);
                if (obj instanceof LoginUser) {
                    LoginUser oldUser = (LoginUser) obj;
                    // 如果是同一个用户名但不是当前token，则删除（旧会话）
                    if (username.equals(oldUser.getUsername()) && !key.equals(TOKEN_PREFIX + currentToken)) {
                        redisTemplate.delete(key);
                        log.info("踢出旧会话: {}, token: {}", username, SecurityUtils.maskToken(oldUser.getToken()));
                    }
                }
            } catch (Exception e) {
                log.warn("处理旧会话失败: {}", e.getMessage());
            }
        }
    }

    private boolean isPasswordStrong(String password, int minLength) {
        if (password == null || password.length() < minLength || password.length() > 20) {
            return false;
        }
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecial = true;
        }
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }
}
