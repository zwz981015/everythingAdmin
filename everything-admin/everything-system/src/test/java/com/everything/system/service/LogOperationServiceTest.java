package com.everything.system.service;

import com.everything.system.entity.LogOperation;
import com.everything.system.mapper.LogOperationMapper;
import com.everything.system.service.impl.LogOperationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * LogOperationService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LogOperationService 操作日志服务测试")
class LogOperationServiceTest {

    @Mock
    private LogOperationMapper logOperationMapper;

    private LogOperationServiceImpl logOperationService;

    @BeforeEach
    void setUp() {
        logOperationService = new LogOperationServiceImpl(logOperationMapper);
    }

    @Test
    @DisplayName("保存操作日志成功")
    void saveLog_success() {
        // Given
        LogOperation log = createTestLog();

        // When
        logOperationService.saveLog(log);

        // Then
        verify(logOperationMapper, times(1)).insert(log);
    }

    @Test
    @DisplayName("分页查询操作日志 - 按用户名筛选")
    void pageLogs_withUsernameFilter() {
        // Given
        when(logOperationMapper.selectPage(any(), any())).thenReturn(null);

        // When
        logOperationService.page(1, 10, "admin", null, null);

        // Then
        verify(logOperationMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询操作日志 - 按操作类型筛选")
    void pageLogs_withOperationFilter() {
        // Given
        when(logOperationMapper.selectPage(any(), any())).thenReturn(null);

        // When
        logOperationService.page(1, 10, null, "CREATE", null);

        // Then
        verify(logOperationMapper, times(1)).selectPage(any(), any());
    }

    @Test
    @DisplayName("分页查询操作日志 - 按状态筛选")
    void pageLogs_withStatusFilter() {
        // Given
        when(logOperationMapper.selectPage(any(), any())).thenReturn(null);

        // When
        logOperationService.page(1, 10, null, null, 1);

        // Then
        verify(logOperationMapper, times(1)).selectPage(any(), any());
    }

    private LogOperation createTestLog() {
        LogOperation log = new LogOperation();
        log.setUserId(1L);
        log.setUsername("admin");
        log.setOperation("创建用户");
        log.setMethod("UserController.create");
        log.setRequestUrl("/api/system/user");
        log.setRequestMethod("POST");
        log.setStatus(1);
        log.setIp("127.0.0.1");
        return log;
    }
}
