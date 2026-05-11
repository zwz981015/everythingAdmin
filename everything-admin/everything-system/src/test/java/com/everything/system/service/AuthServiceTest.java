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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
