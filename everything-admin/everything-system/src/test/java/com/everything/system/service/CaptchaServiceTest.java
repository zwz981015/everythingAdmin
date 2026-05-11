package com.everything.system.service;

import com.everything.system.service.impl.CaptchaServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * CaptchaService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CaptchaService 验证码服务测试")
class CaptchaServiceTest {

    @Mock
    private com.everything.system.mapper.SysConfigMapper sysConfigMapper;

    @Mock
    private org.springframework.data.redis.core.RedisTemplate<String, Object> redisTemplate;

    @Mock
    private org.springframework.data.redis.core.ValueOperations<String, Object> valueOperations;

    @Test
    @DisplayName("验证码开关关闭时不应生成验证码")
    void generateCaptcha_whenDisabled_shouldReturnNull() {
        // Given
        CaptchaServiceImpl captchaService = new CaptchaServiceImpl(sysConfigMapper, redisTemplate);
        when(sysConfigMapper.selectByKey("sys.login.captcha")).thenReturn("false");

        // When
        var result = captchaService.generateCaptcha();

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("验证码开关开启时应生成验证码")
    void generateCaptcha_whenEnabled_shouldReturnCaptcha() {
        // Given
        CaptchaServiceImpl captchaService = new CaptchaServiceImpl(sysConfigMapper, redisTemplate);
        when(sysConfigMapper.selectByKey("sys.login.captcha")).thenReturn("true");
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        // When
        var result = captchaService.generateCaptcha();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.get("code")).isNotBlank();
        assertThat(result.get("image")).isNotBlank();
        assertThat(result.get("captchaKey")).isNotBlank();
    }

    @Test
    @DisplayName("验证正确验证码应返回成功")
    void verifyCaptcha_withCorrectCode_shouldReturnTrue() {
        // Given
        CaptchaServiceImpl captchaService = new CaptchaServiceImpl(sysConfigMapper, redisTemplate);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("admin:captcha:123")).thenReturn("ABCD1234");

        // When
        boolean result = captchaService.verifyCaptcha("123", "ABCD1234");

        // Then
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("验证错误验证码应返回失败")
    void verifyCaptcha_withWrongCode_shouldReturnFalse() {
        // Given
        CaptchaServiceImpl captchaService = new CaptchaServiceImpl(sysConfigMapper, redisTemplate);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("admin:captcha:123")).thenReturn("ABCD1234");

        // When
        boolean result = captchaService.verifyCaptcha("123", "WRONG");

        // Then
        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("验证过期验证码应返回失败")
    void verifyCaptcha_whenExpired_shouldReturnFalse() {
        // Given
        CaptchaServiceImpl captchaService = new CaptchaServiceImpl(sysConfigMapper, redisTemplate);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("admin:captcha:123")).thenReturn(null); // 已过期

        // When
        boolean result = captchaService.verifyCaptcha("123", "ABCD1234");

        // Then
        assertThat(result).isFalse();
    }
}
