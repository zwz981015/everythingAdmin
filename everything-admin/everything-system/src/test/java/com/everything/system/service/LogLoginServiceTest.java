package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.LogLogin;
import com.everything.system.mapper.LogLoginMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LogLoginService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogLoginService 登录日志服务测试")
class LogLoginServiceTest {

    @Mock
    private LogLoginMapper logLoginMapper;

    private LogLoginService logLoginService;

    @BeforeEach
    void setUp() {
        logLoginService = new LogLoginService(logLoginMapper);
    }

    @Nested
    @DisplayName("recordLogin 记录登录日志")
    class RecordLogin {

        @Test
        @DisplayName("成功记录登录日志 - 所有字段正确设置")
        void recordLogin_allFieldsSet() {
            // When
            logLoginService.recordLogin(1L, "admin", "127.0.0.1", "本地", "Chrome", 1, null);

            // Then
            ArgumentCaptor<LogLogin> captor = ArgumentCaptor.forClass(LogLogin.class);
            verify(logLoginMapper, times(1)).insert(captor.capture());

            LogLogin captured = captor.getValue();
            assertThat(captured.getUserId()).isEqualTo(1L);
            assertThat(captured.getUsername()).isEqualTo("admin");
            assertThat(captured.getIp()).isEqualTo("127.0.0.1");
            assertThat(captured.getLocation()).isEqualTo("本地");
            assertThat(captured.getDevice()).isEqualTo("Chrome");
            assertThat(captured.getStatus()).isEqualTo(1);
            assertThat(captured.getErrorMsg()).isNull();
        }

        @Test
        @DisplayName("登录类型固定为 '1'")
        void recordLogin_loginTypeAlwaysOne() {
            // When
            logLoginService.recordLogin(1L, "admin", "127.0.0.1", "本地", "Chrome", 1, null);

            // Then
            ArgumentCaptor<LogLogin> captor = ArgumentCaptor.forClass(LogLogin.class);
            verify(logLoginMapper).insert(captor.capture());

            assertThat(captor.getValue().getLoginType()).isEqualTo("1");
        }

        @Test
        @DisplayName("登录时间自动设置")
        void recordLogin_loginTimeSet() {
            // When
            logLoginService.recordLogin(1L, "admin", "127.0.0.1", "本地", "Chrome", 1, null);

            // Then
            ArgumentCaptor<LogLogin> captor = ArgumentCaptor.forClass(LogLogin.class);
            verify(logLoginMapper).insert(captor.capture());

            assertThat(captor.getValue().getLoginTime()).isNotNull();
        }

        @Test
        @DisplayName("登录失败时记录错误信息")
        void recordLogin_withErrorMsg() {
            // When
            logLoginService.recordLogin(1L, "admin", "127.0.0.1", "本地", "Chrome", 0, "密码错误");

            // Then
            ArgumentCaptor<LogLogin> captor = ArgumentCaptor.forClass(LogLogin.class);
            verify(logLoginMapper).insert(captor.capture());

            LogLogin captured = captor.getValue();
            assertThat(captured.getStatus()).isEqualTo(0);
            assertThat(captured.getErrorMsg()).isEqualTo("密码错误");
        }

        @Test
        @DisplayName("调用 mapper.insert 一次")
        void recordLogin_callsInsertOnce() {
            // When
            logLoginService.recordLogin(1L, "admin", "127.0.0.1", "本地", "Chrome", 1, null);

            // Then
            verify(logLoginMapper, times(1)).insert(any(LogLogin.class));
        }
    }

    @Nested
    @DisplayName("page 分页查询")
    class PageQuery {

        @Test
        @DisplayName("无筛选条件的分页查询")
        void page_noFilters() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, null, null);

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }

        @Test
        @DisplayName("按用户名筛选")
        void page_withUsernameFilter() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, "admin", null);

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }

        @Test
        @DisplayName("按状态筛选")
        void page_withStatusFilter() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, null, "1");

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }

        @Test
        @DisplayName("同时按用户名和状态筛选")
        void page_withBothFilters() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, "admin", "1");

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }

        @Test
        @DisplayName("用户名为空字符串时不添加筛选")
        void page_withEmptyUsername() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, "", null);

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }

        @Test
        @DisplayName("用户名为空白字符串时不添加筛选")
        void page_withBlankUsername() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, "   ", null);

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }

        @Test
        @DisplayName("状态为空字符串时不添加筛选")
        void page_withEmptyStatus() {
            // Given
            when(logLoginMapper.selectPage(any(), any())).thenReturn(new Page<>());

            // When
            logLoginService.page(1, 10, null, "");

            // Then
            verify(logLoginMapper, times(1)).selectPage(any(), any());
        }
    }

    @Nested
    @DisplayName("cleanOldLogs 清理旧日志")
    class CleanOldLogs {

        @Test
        @DisplayName("成功清理旧日志")
        void cleanOldLogs_success() {
            // Given
            when(logLoginMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(5);

            // When
            logLoginService.cleanOldLogs();

            // Then
            verify(logLoginMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("无旧日志时不报错")
        void cleanOldLogs_noOldLogs() {
            // Given
            when(logLoginMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);

            // When & Then
            assertThatCode(() -> logLoginService.cleanOldLogs())
                .doesNotThrowAnyException();

            verify(logLoginMapper, times(1)).delete(any(LambdaQueryWrapper.class));
        }
    }
}
