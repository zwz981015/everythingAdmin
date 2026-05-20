package com.everything.system.service;

import com.everything.common.exception.AuthException;
import com.everything.common.security.JwtUtils;
import com.everything.common.security.LoginUser;
import com.everything.system.entity.User;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.UserMapper;
import com.everything.system.mapper.UserRoleMapper;
import com.everything.system.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.ServiceException;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * AuthService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService 认证服务测试")
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private UserRoleMapper userRoleMapper;

    @Mock
    private MenuMapper menuMapper;

    @Mock
    private DeptMapper deptMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private LogLoginService logLoginService;

    @Mock
    private ConfigService configService;

    @Mock
    private CaptchaService captchaService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userMapper, userRoleMapper, menuMapper, deptMapper,
                passwordEncoder, jwtUtils, redisTemplate, logLoginService, configService, captchaService
        );
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        // 默认配置
        lenient().when(configService.getLoginMaxFailCount()).thenReturn(5);
        lenient().when(captchaService.isCaptchaEnabled()).thenReturn(false);
        lenient().when(configService.getPasswordMinLength()).thenReturn(8);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("登录成功 - 返回 token 和用户信息")
    void login_success() {
        // Given
        String username = "admin";
        String password = "admin123";
        User user = createTestUser(1L, username, password);

        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(true);
        when(jwtUtils.generateToken(username)).thenReturn("test-token");
        when(userRoleMapper.selectList(any())).thenReturn(Collections.emptyList());

        // When
        Map<String, Object> result = authService.login(username, password);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.get("token")).isEqualTo("test-token");
        assertThat(result.get("userInfo")).isInstanceOf(LoginUser.class);

        LoginUser loginUser = (LoginUser) result.get("userInfo");
        assertThat(loginUser.getUsername()).isEqualTo(username);
        assertThat(loginUser.getToken()).isEqualTo("test-token");
    }

    @Test
    @DisplayName("登录失败 - 用户不存在")
    void login_userNotFound() {
        // Given
        when(userMapper.selectOne(any())).thenReturn(null);

        // When/Then
        assertThatThrownBy(() -> authService.login("nonexistent", "password"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    @DisplayName("登录失败 - 密码错误")
    void login_wrongPassword() {
        // Given
        User user = createTestUser(1L, "admin", "encryptedPassword");
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("wrongPassword", user.getPassword())).thenReturn(false);

        // When/Then
        assertThatThrownBy(() -> authService.login("admin", "wrongPassword"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("用户名或密码错误");
    }

    @Test
    @DisplayName("登录失败 - 账号被禁用")
    void login_accountDisabled() {
        // Given
        User user = createTestUser(1L, "admin", "admin123");
        user.setStatus(0); // 禁用
        when(userMapper.selectOne(any())).thenReturn(user);
        when(passwordEncoder.matches("admin123", user.getPassword())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> authService.login("admin", "admin123"))
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("账号已被禁用");
    }

    @Test
    @DisplayName("获取用户信息成功")
    void getUserInfo_success() {
        // Given
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        // When
        Map<String, Object> result = authService.getUserInfo();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.get("userId")).isEqualTo(1L);
        assertThat(result.get("username")).isEqualTo("admin");
        assertThat(result.get("nickname")).isEqualTo("管理员");
        assertThat(result.get("permissions")).isInstanceOf(List.class);
        assertThat(result.get("menus")).isInstanceOf(List.class);
    }

    @Test
    @DisplayName("获取用户信息失败 - 未登录")
    void getUserInfo_notLoggedIn() {
        // Given
        setCurrentLoginUser(null);

        // When/Then
        assertThatThrownBy(() -> authService.getUserInfo())
                .isInstanceOf(AuthException.class)
                .hasMessageContaining("用户未登录");
    }

    // ============ Phase 3.3: updateProfile 增强测试 ============

    @Test
    @DisplayName("更新个人资料 - 支持 gender 字段")
    void updateProfile_withGender() {
        // Given
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        User existingUser = createTestUser(1L, "admin", "encodedPwd");
        when(userMapper.selectById(1L)).thenReturn(existingUser);
        when(userMapper.updateById(any())).thenReturn(1);

        // When
        authService.updateProfile("新昵称", "new@example.com", "13900139000", "new-avatar.png", "1");

        // Then
        verify(userMapper).updateById(argThat(user ->
                "新昵称".equals(user.getNickname())
                        && "new@example.com".equals(user.getEmail())
                        && "13900139000".equals(user.getPhone())
                        && "new-avatar.png".equals(user.getAvatar())
                        && "1".equals(user.getGender())
        ));
    }

    @Test
    @DisplayName("更新个人资料 - 邮箱已被其他用户使用时抛异常")
    void updateProfile_emailAlreadyUsedByOther() {
        // Given
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        User existingUser = createTestUser(1L, "admin", "encodedPwd");
        when(userMapper.selectById(1L)).thenReturn(existingUser);

        // 模拟邮箱已被 id=2 的用户使用
        User otherUser = createTestUser(2L, "other", "encodedPwd");
        otherUser.setEmail("taken@example.com");
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(otherUser);

        // When/Then
        assertThatThrownBy(() -> authService.updateProfile("昵称", "taken@example.com", "13800138000", null, null))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("邮箱已被其他用户使用");
    }

    @Test
    @DisplayName("更新个人资料 - 邮箱未被占用时正常更新")
    void updateProfile_emailNotTaken() {
        // Given
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        User existingUser = createTestUser(1L, "admin", "encodedPwd");
        when(userMapper.selectById(1L)).thenReturn(existingUser);
        when(userMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(userMapper.updateById(any())).thenReturn(1);

        // When
        authService.updateProfile("昵称", "available@example.com", "13800138000", null, null);

        // Then
        verify(userMapper).updateById(any());
    }

    // ============ Phase 3.3: changePassword 增强测试 ============

    @Test
    @DisplayName("修改密码 - 新旧密码相同时抛异常")
    void changePassword_sameAsOldPassword() {
        // Given
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        // When/Then - 同密码检查在查询用户之前，无需 stub mapper
        assertThatThrownBy(() -> authService.changePassword("SamePass1!", "SamePass1!"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("新密码不能与旧密码相同");
    }

    @Test
    @DisplayName("修改密码 - 新旧密码相同时优先于密码强度校验")
    void changePassword_sameAsOldPassword_checkedBeforeStrength() {
        // Given - 新密码与旧密码相同，且密码强度不足（纯小写）
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        // When/Then - 应抛出"新旧密码相同"而非密码强度错误
        assertThatThrownBy(() -> authService.changePassword("weak", "weak"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("新密码不能与旧密码相同");
    }

    @Test
    @DisplayName("修改密码 - 密码强度不足时抛异常")
    void changePassword_weakPassword_throwsException() {
        // Given - 密码强度检查在查询用户之前，无需 stub mapper
        LoginUser loginUser = createLoginUser();
        setCurrentLoginUser(loginUser);

        // When/Then - 新密码与旧密码不同，但强度不足
        assertThatThrownBy(() -> authService.changePassword("OldPass1!", "weak"))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("密码必须包含");
    }

    @Test
    @DisplayName("修改密码 - 成功后清除 Redis token 缓存")
    void changePassword_clearsRedisCache() {
        // Given
        LoginUser loginUser = createLoginUser();
        loginUser.setToken("test-token");
        setCurrentLoginUser(loginUser);

        User existingUser = createTestUser(1L, "admin", "encodedPwd");
        when(userMapper.selectById(1L)).thenReturn(existingUser);
        when(passwordEncoder.matches("OldPass1!", "encodedPwd")).thenReturn(true);
        when(passwordEncoder.encode("NewPass2!")).thenReturn("newEncodedPwd");
        when(userMapper.updateById(any())).thenReturn(1);

        // When
        authService.changePassword("OldPass1!", "NewPass2!");

        // Then
        verify(redisTemplate).delete("admin:token:test-token");
    }

    // ============ Helper Methods ============

    private User createTestUser(Long id, String username, String password) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname("测试用户");
        user.setStatus(1);
        return user;
    }

    private LoginUser createLoginUser() {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(1L);
        loginUser.setUsername("admin");
        loginUser.setNickname("管理员");
        loginUser.setEmail("admin@example.com");
        loginUser.setPhone("13800138000");
        loginUser.setAvatar("avatar.png");
        loginUser.setDeptId(1L);
        loginUser.setPermissions(Set.of("system:user:list", "system:user:add"));
        loginUser.setMenus(Set.of("/system/user", "/system/role"));
        loginUser.setToken("test-token");
        return loginUser;
    }

    private void setCurrentLoginUser(LoginUser loginUser) {
        var authentication = mock(org.springframework.security.core.Authentication.class);
        when(authentication.getPrincipal()).thenReturn(loginUser);
        var securityContext = mock(org.springframework.security.core.context.SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        org.springframework.security.core.context.SecurityContextHolder.setContext(securityContext);
    }
}
