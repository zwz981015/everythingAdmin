package com.everything.system.service;

import com.everything.system.service.impl.ConfigServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * ConfigService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ConfigService 配置服务测试")
class ConfigServiceTest {

    @Mock
    private com.everything.system.mapper.SysConfigMapper sysConfigMapper;

    @Test
    @DisplayName("获取登录失败最大次数配置")
    void getLoginMaxFailCount_shouldReturnConfiguredValue() {
        // Given - 模拟配置值为5
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.login.maxFailCount")).thenReturn("5");

        // When
        int maxFailCount = configService.getLoginMaxFailCount();

        // Then
        assertThat(maxFailCount).isEqualTo(5);
    }

    @Test
    @DisplayName("获取密码最小长度配置")
    void getPasswordMinLength_shouldReturnConfiguredValue() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.password.minLength")).thenReturn("8");

        // When
        int minLength = configService.getPasswordMinLength();

        // Then
        assertThat(minLength).isEqualTo(8);
    }

    @Test
    @DisplayName("获取Token有效期配置")
    void getTokenExpire_shouldReturnConfiguredValue() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.token.expire")).thenReturn("86400");

        // When
        long tokenExpire = configService.getTokenExpire();

        // Then
        assertThat(tokenExpire).isEqualTo(86400);
    }

    @Test
    @DisplayName("获取是否开启验证码配置")
    void isCaptchaEnabled_shouldReturnTrue() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.login.captcha")).thenReturn("true");

        // When
        boolean enabled = configService.isCaptchaEnabled();

        // Then
        assertThat(enabled).isTrue();
    }

    @Test
    @DisplayName("获取是否开启验证码配置-关闭")
    void isCaptchaEnabled_shouldReturnFalse() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.login.captcha")).thenReturn("false");

        // When
        boolean enabled = configService.isCaptchaEnabled();

        // Then
        assertThat(enabled).isFalse();
    }

    @Test
    @DisplayName("配置不存在时使用默认值")
    void getLoginMaxFailCount_shouldReturnDefaultWhenNotFound() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.login.maxFailCount")).thenReturn(null);

        // When
        int maxFailCount = configService.getLoginMaxFailCount();

        // Then
        assertThat(maxFailCount).isEqualTo(5); // 默认值5
    }

    @Test
    @DisplayName("配置值非法时使用默认值")
    void getPasswordMinLength_shouldReturnDefaultWhenInvalid() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.password.minLength")).thenReturn("invalid");

        // When
        int minLength = configService.getPasswordMinLength();

        // Then
        assertThat(minLength).isEqualTo(8); // 默认值8
    }

    @Test
    @DisplayName("获取文件上传大小限制")
    void getUploadMaxSize_shouldReturnConfiguredValue() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.upload.maxSize")).thenReturn("10");

        // When
        int maxSize = configService.getUploadMaxSize();

        // Then
        assertThat(maxSize).isEqualTo(10);
    }

    @Test
    @DisplayName("获取允许上传的文件类型")
    void getUploadAllowTypes_shouldReturnConfiguredValue() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.upload.allowTypes")).thenReturn("jpg,jpeg,png,gif,pdf");

        // When
        String allowTypes = configService.getUploadAllowTypes();

        // Then
        assertThat(allowTypes).isEqualTo("jpg,jpeg,png,gif,pdf");
    }

    @Test
    @DisplayName("获取系统名称")
    void getSystemName_shouldReturnConfiguredValue() {
        // Given
        ConfigServiceImpl configService = new ConfigServiceImpl(sysConfigMapper);
        when(sysConfigMapper.selectByKey("sys.system.name")).thenReturn("EverythingAdmin");

        // When
        String systemName = configService.getSystemName();

        // Then
        assertThat(systemName).isEqualTo("EverythingAdmin");
    }
}
