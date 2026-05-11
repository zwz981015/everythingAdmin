package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Job;
import com.everything.system.mapper.JobMapper;
import com.everything.system.quartz.ScheduleUtils;
import com.everything.system.service.JobService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.Scheduler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 定时任务服务实现
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class JobServiceImpl implements JobService {

    private final JobMapper jobMapper;
    private final Scheduler scheduler;

    @Override
    public Page<Job> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<Job> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Job> wrapper = new LambdaQueryWrapper<>();

        String jobName = (String) query.get("jobName");
        String jobGroup = (String) query.get("jobGroup");
        String status = (String) query.get("status");

        if (StringUtils.isNotBlank(jobName)) {
            wrapper.like(Job::getJobName, jobName);
        }
        if (StringUtils.isNotBlank(jobGroup)) {
            wrapper.eq(Job::getJobGroup, jobGroup);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(Job::getStatus, status);
        }
        wrapper.orderByDesc(Job::getCreateTime);

        return jobMapper.selectPage(page, wrapper);
    }

    @Override
    public Job getById(Long jobId) {
        return jobMapper.selectById(jobId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertJob(Job job) {
        if (!ScheduleUtils.isValidCron(job.getCronExpression())) {
            throw new ServiceException("Cron表达式不正确");
        }
        jobMapper.insert(job);
        ScheduleUtils.createScheduleJob(scheduler, job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJob(Job job) {
        if (!ScheduleUtils.isValidCron(job.getCronExpression())) {
            throw new ServiceException("Cron表达式不正确");
        }
        jobMapper.updateById(job);
        ScheduleUtils.createScheduleJob(scheduler, job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteJobByIds(List<Long> jobIds) {
        for (Long jobId : jobIds) {
            Job job = jobMapper.selectById(jobId);
            if (job != null) {
                ScheduleUtils.deleteJob(scheduler, jobId, job.getJobGroup());
                jobMapper.deleteById(jobId);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pauseJob(Long jobId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new ServiceException("任务不存在");
        }
        job.setStatus(0);
        jobMapper.updateById(job);
        ScheduleUtils.pauseJob(scheduler, jobId, job.getJobGroup());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resumeJob(Long jobId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new ServiceException("任务不存在");
        }
        job.setStatus(1);
        jobMapper.updateById(job);
        ScheduleUtils.resumeJob(scheduler, jobId, job.getJobGroup());
    }

    @Override
    public void runOnce(Long jobId) {
        Job job = jobMapper.selectById(jobId);
        if (job == null) {
            throw new ServiceException("任务不存在");
        }
        ScheduleUtils.runOnce(scheduler, jobId, job.getJobGroup());
    }

    @PostConstruct
    @Override
    public void initSchedule() {
        List<Job> jobs = jobMapper.selectList(new LambdaQueryWrapper<Job>().eq(Job::getStatus, 1));
        for (Job job : jobs) {
            ScheduleUtils.createScheduleJob(scheduler, job);
        }
        log.info("定时任务初始化完成，共加载 {} 个任务", jobs.size());
    }
}
