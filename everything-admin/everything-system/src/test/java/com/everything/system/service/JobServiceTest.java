package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Job;
import com.everything.system.mapper.JobMapper;
import com.everything.system.quartz.ScheduleUtils;
import com.everything.system.service.impl.JobServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.Scheduler;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JobService 定时任务服务测试")
class JobServiceTest {

    @Mock
    private JobMapper jobMapper;

    @Mock
    private Scheduler scheduler;

    private JobServiceImpl jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobServiceImpl(jobMapper, scheduler);
    }

    private Job createTestJob(Long jobId, String name, String group, String cron, int status) {
        Job job = new Job();
        job.setJobId(jobId);
        job.setJobName(name);
        job.setJobGroup(group);
        job.setCronExpression(cron);
        job.setInvokeTarget("testTask.run");
        job.setStatus(status);
        job.setConcurrent(0);
        job.setCreateTime(new Date());
        return job;
    }

    // ==================== pageList ====================

    @Nested
    @DisplayName("分页查询")
    class PageListTests {

        @Test
        @DisplayName("无查询条件时返回分页结果")
        void pageList_noQuery_shouldReturnPage() {
            Page<Job> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(jobMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Page<Job> result = jobService.pageList(new HashMap<>(), 1, 10);

            assertThat(result).isNotNull();
            verify(jobMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按任务名称查询")
        void pageList_withJobNameFilter_shouldApplyLikeQuery() {
            Page<Job> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(jobMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("jobName", "test");
            jobService.pageList(query, 1, 10);

            verify(jobMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按任务组名和状态查询")
        void pageList_withGroupAndStatus_shouldApplyFilters() {
            Page<Job> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(jobMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("jobGroup", "SYSTEM");
            query.put("status", "1");
            jobService.pageList(query, 1, 10);

            verify(jobMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }
    }

    // ==================== getById ====================

    @Nested
    @DisplayName("根据ID查询")
    class GetByIdTests {

        @Test
        @DisplayName("任务存在时返回任务")
        void getById_existingJob_shouldReturnJob() {
            Job job = createTestJob(1L, "测试任务", "SYSTEM", "0/5 * * * * ?", 1);
            when(jobMapper.selectById(1L)).thenReturn(job);

            Job result = jobService.getById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getJobName()).isEqualTo("测试任务");
        }

        @Test
        @DisplayName("任务不存在时返回null")
        void getById_nonExistingJob_shouldReturnNull() {
            when(jobMapper.selectById(999L)).thenReturn(null);

            Job result = jobService.getById(999L);

            assertThat(result).isNull();
        }
    }

    // ==================== insertJob ====================

    @Nested
    @DisplayName("新增任务")
    class InsertJobTests {

        @Test
        @DisplayName("有效的Cron表达式时创建任务")
        void insertJob_validCron_shouldInsertAndSchedule() {
            Job job = createTestJob(null, "新任务", "SYSTEM", "0/5 * * * * ?", 1);
            when(jobMapper.insert(any(Job.class))).thenReturn(1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                mocked.when(() -> ScheduleUtils.isValidCron("0/5 * * * * ?")).thenReturn(true);

                jobService.insertJob(job);

                verify(jobMapper).insert(job);
                mocked.verify(() -> ScheduleUtils.createScheduleJob(scheduler, job));
            }
        }

        @Test
        @DisplayName("无效的Cron表达式时抛出异常")
        void insertJob_invalidCron_shouldThrowException() {
            Job job = createTestJob(null, "新任务", "SYSTEM", "invalid_cron", 1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                mocked.when(() -> ScheduleUtils.isValidCron("invalid_cron")).thenReturn(false);

                assertThatThrownBy(() -> jobService.insertJob(job))
                        .isInstanceOf(ServiceException.class)
                        .hasMessage("Cron表达式不正确");

                verify(jobMapper, never()).insert(any());
            }
        }
    }

    // ==================== updateJob ====================

    @Nested
    @DisplayName("更新任务")
    class UpdateJobTests {

        @Test
        @DisplayName("有效的Cron表达式时更新任务")
        void updateJob_validCron_shouldUpdateAndReschedule() {
            Job job = createTestJob(1L, "更新任务", "SYSTEM", "0/10 * * * * ?", 1);
            when(jobMapper.updateById(any(Job.class))).thenReturn(1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                mocked.when(() -> ScheduleUtils.isValidCron("0/10 * * * * ?")).thenReturn(true);

                jobService.updateJob(job);

                verify(jobMapper).updateById(job);
                mocked.verify(() -> ScheduleUtils.createScheduleJob(scheduler, job));
            }
        }

        @Test
        @DisplayName("无效的Cron表达式时抛出异常")
        void updateJob_invalidCron_shouldThrowException() {
            Job job = createTestJob(1L, "更新任务", "SYSTEM", "bad_cron", 1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                mocked.when(() -> ScheduleUtils.isValidCron("bad_cron")).thenReturn(false);

                assertThatThrownBy(() -> jobService.updateJob(job))
                        .isInstanceOf(ServiceException.class)
                        .hasMessage("Cron表达式不正确");
            }
        }
    }

    // ==================== deleteJobByIds ====================

    @Nested
    @DisplayName("删除任务")
    class DeleteJobByIdsTests {

        @Test
        @DisplayName("正常删除存在的任务")
        void deleteJobByIds_existingJobs_shouldDeleteAll() {
            Job job1 = createTestJob(1L, "任务1", "SYSTEM", "0/5 * * * * ?", 1);
            Job job2 = createTestJob(2L, "任务2", "SYSTEM", "0/10 * * * * ?", 1);
            when(jobMapper.selectById(1L)).thenReturn(job1);
            when(jobMapper.selectById(2L)).thenReturn(job2);
            when(jobMapper.deleteById(anyLong())).thenReturn(1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                jobService.deleteJobByIds(Arrays.asList(1L, 2L));

                verify(jobMapper).deleteById(1L);
                verify(jobMapper).deleteById(2L);
                mocked.verify(() -> ScheduleUtils.deleteJob(scheduler, 1L, "SYSTEM"));
                mocked.verify(() -> ScheduleUtils.deleteJob(scheduler, 2L, "SYSTEM"));
            }
        }

        @Test
        @DisplayName("删除不存在的任务时跳过")
        void deleteJobByIds_nonExistingJob_shouldSkip() {
            when(jobMapper.selectById(999L)).thenReturn(null);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                jobService.deleteJobByIds(Collections.singletonList(999L));

                verify(jobMapper, never()).deleteById(999L);
            }
        }
    }

    // ==================== pauseJob ====================

    @Nested
    @DisplayName("暂停任务")
    class PauseJobTests {

        @Test
        @DisplayName("正常暂停任务")
        void pauseJob_existingJob_shouldPauseAndSetStatusTo0() {
            Job job = createTestJob(1L, "测试任务", "SYSTEM", "0/5 * * * * ?", 1);
            when(jobMapper.selectById(1L)).thenReturn(job);
            when(jobMapper.updateById(any(Job.class))).thenReturn(1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                jobService.pauseJob(1L);

                assertThat(job.getStatus()).isEqualTo(0);
                verify(jobMapper).updateById(job);
                mocked.verify(() -> ScheduleUtils.pauseJob(scheduler, 1L, "SYSTEM"));
            }
        }

        @Test
        @DisplayName("任务不存在时抛出异常")
        void pauseJob_nonExistingJob_shouldThrowException() {
            when(jobMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> jobService.pauseJob(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("任务不存在");
        }
    }

    // ==================== resumeJob ====================

    @Nested
    @DisplayName("恢复任务")
    class ResumeJobTests {

        @Test
        @DisplayName("正常恢复任务")
        void resumeJob_existingJob_shouldResumeAndSetStatusTo1() {
            Job job = createTestJob(1L, "测试任务", "SYSTEM", "0/5 * * * * ?", 0);
            when(jobMapper.selectById(1L)).thenReturn(job);
            when(jobMapper.updateById(any(Job.class))).thenReturn(1);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                jobService.resumeJob(1L);

                assertThat(job.getStatus()).isEqualTo(1);
                verify(jobMapper).updateById(job);
                mocked.verify(() -> ScheduleUtils.resumeJob(scheduler, 1L, "SYSTEM"));
            }
        }

        @Test
        @DisplayName("任务不存在时抛出异常")
        void resumeJob_nonExistingJob_shouldThrowException() {
            when(jobMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> jobService.resumeJob(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("任务不存在");
        }
    }

    // ==================== runOnce ====================

    @Nested
    @DisplayName("执行一次")
    class RunOnceTests {

        @Test
        @DisplayName("正常执行一次任务")
        void runOnce_existingJob_shouldTriggerJob() {
            Job job = createTestJob(1L, "测试任务", "SYSTEM", "0/5 * * * * ?", 1);
            when(jobMapper.selectById(1L)).thenReturn(job);

            try (MockedStatic<ScheduleUtils> mocked = mockStatic(ScheduleUtils.class)) {
                jobService.runOnce(1L);

                mocked.verify(() -> ScheduleUtils.runOnce(scheduler, 1L, "SYSTEM"));
            }
        }

        @Test
        @DisplayName("任务不存在时抛出异常")
        void runOnce_nonExistingJob_shouldThrowException() {
            when(jobMapper.selectById(999L)).thenReturn(null);

            assertThatThrownBy(() -> jobService.runOnce(999L))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("任务不存在");
        }
    }
}
