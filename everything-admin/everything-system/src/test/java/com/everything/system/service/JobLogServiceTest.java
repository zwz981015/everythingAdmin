package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.JobLog;
import com.everything.system.mapper.JobLogMapper;
import com.everything.system.service.impl.JobLogServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JobLogService 定时任务日志服务测试")
class JobLogServiceTest {

    @Mock
    private JobLogMapper jobLogMapper;

    private JobLogServiceImpl jobLogService;

    @BeforeEach
    void setUp() {
        jobLogService = new JobLogServiceImpl(jobLogMapper);
    }

    private JobLog createTestJobLog(Long logId, Long jobId, String jobName, String jobGroup, int status) {
        JobLog log = new JobLog();
        log.setJobLogId(logId);
        log.setJobId(jobId);
        log.setJobName(jobName);
        log.setJobGroup(jobGroup);
        log.setInvokeTarget("testTask.run");
        log.setStatus(status);
        log.setCreateTime(new Date());
        return log;
    }

    // ==================== pageList ====================

    @Nested
    @DisplayName("分页查询")
    class PageListTests {

        @Test
        @DisplayName("无查询条件时返回分页结果")
        void pageList_noQuery_shouldReturnPage() {
            Page<JobLog> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(jobLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Page<JobLog> result = jobLogService.pageList(new HashMap<>(), 1, 10);

            assertThat(result).isNotNull();
            verify(jobLogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按任务名称查询")
        void pageList_withJobNameFilter_shouldApplyLikeQuery() {
            Page<JobLog> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(jobLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("jobName", "test");
            jobLogService.pageList(query, 1, 10);

            verify(jobLogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按任务组名和状态查询")
        void pageList_withGroupAndStatus_shouldApplyFilters() {
            Page<JobLog> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(jobLogMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("jobGroup", "SYSTEM");
            query.put("status", "1");
            jobLogService.pageList(query, 1, 10);

            verify(jobLogMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }
    }

    // ==================== getById ====================

    @Nested
    @DisplayName("根据ID查询")
    class GetByIdTests {

        @Test
        @DisplayName("日志存在时返回日志")
        void getById_existingLog_shouldReturnLog() {
            JobLog log = createTestJobLog(1L, 1L, "测试任务", "SYSTEM", 1);
            when(jobLogMapper.selectById(1L)).thenReturn(log);

            JobLog result = jobLogService.getById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getJobName()).isEqualTo("测试任务");
        }

        @Test
        @DisplayName("日志不存在时返回null")
        void getById_nonExistingLog_shouldReturnNull() {
            when(jobLogMapper.selectById(999L)).thenReturn(null);

            JobLog result = jobLogService.getById(999L);

            assertThat(result).isNull();
        }
    }

    // ==================== deleteJobLogByIds ====================

    @Nested
    @DisplayName("批量删除日志")
    class DeleteJobLogByIdsTests {

        @Test
        @DisplayName("正常批量删除日志")
        void deleteJobLogByIds_validIds_shouldDeleteAll() {
            when(jobLogMapper.deleteBatchIds(Arrays.asList(1L, 2L, 3L))).thenReturn(3);

            jobLogService.deleteJobLogByIds(Arrays.asList(1L, 2L, 3L));

            verify(jobLogMapper).deleteBatchIds(Arrays.asList(1L, 2L, 3L));
        }

        @Test
        @DisplayName("删除单条日志")
        void deleteJobLogByIds_singleId_shouldDelete() {
            when(jobLogMapper.deleteBatchIds(Collections.singletonList(1L))).thenReturn(1);

            jobLogService.deleteJobLogByIds(Collections.singletonList(1L));

            verify(jobLogMapper).deleteBatchIds(Collections.singletonList(1L));
        }
    }

    // ==================== cleanJobLog ====================

    @Nested
    @DisplayName("清空日志")
    class CleanJobLogTests {

        @Test
        @DisplayName("清空所有日志")
        void cleanJobLog_shouldDeleteAll() {
            when(jobLogMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(100);

            jobLogService.cleanJobLog();

            verify(jobLogMapper).delete(any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("无日志时调用删除不影响结果")
        void cleanJobLog_noLogs_shouldStillCallDelete() {
            when(jobLogMapper.delete(any(LambdaQueryWrapper.class))).thenReturn(0);

            jobLogService.cleanJobLog();

            verify(jobLogMapper).delete(any(LambdaQueryWrapper.class));
        }
    }
}
