package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.AuthException;
import com.everything.common.exception.ServiceException;
import com.everything.common.security.JwtUtils;
import com.everything.common.security.LoginUser;
import com.everything.system.entity.Menu;
import com.everything.system.entity.User;
import com.everything.system.entity.UserRole;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.UserMapper;
import com.everything.system.mapper.UserRoleMapper;
import com.everything.system.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String TOKEN_PREFIX = "admin:token:";

    @Override
    @Transactional
    public Map<String, Object> login(String username, String password) {
        // 查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username)
                .eq(User::getDeleted, 0));

        if (user == null) {
            throw new AuthException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new AuthException("用户名或密码错误");
        }

        // 验证状态
        if (user.getStatus() == 0) {
            throw new AuthException("账号已被禁用");
        }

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
        result.put("deptId", loginUser.getDeptId());
        result.put("permissions", loginUser.getPermissions());
        result.put("menus", loginUser.getMenus());
        return result;
    }

    @Override
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        LoginUser loginUser = getCurrentLoginUser();
        if (loginUser == null) {
            throw new AuthException("用户未登录");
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
}
