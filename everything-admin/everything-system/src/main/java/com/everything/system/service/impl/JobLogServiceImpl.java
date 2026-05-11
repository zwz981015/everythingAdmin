package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.JobLog;
import com.everything.system.mapper.JobLogMapper;
import com.everything.system.service.JobLogService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 定时任务日志服务实现
 */
@RequiredArgsConstructor
@Service
public class JobLogServiceImpl implements JobLogService {

    private final JobLogMapper jobLogMapper;

    @Override
    public Page<JobLog> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<JobLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<JobLog> wrapper = new LambdaQueryWrapper<>();

        String jobName = (String) query.get("jobName");
        String jobGroup = (String) query.get("jobGroup");
        String status = (String) query.get("status");

        if (StringUtils.isNotBlank(jobName)) {
            wrapper.like(JobLog::getJobName, jobName);
        }
        if (StringUtils.isNotBlank(jobGroup)) {
            wrapper.eq(JobLog::getJobGroup, jobGroup);
        }
        if (StringUtils.isNotBlank(status)) {
            wrapper.eq(JobLog::getStatus, status);
        }
        wrapper.orderByDesc(JobLog::getCreateTime);

        return jobLogMapper.selectPage(page, wrapper);
    }

    @Override
    public JobLog getById(Long jobLogId) {
        return jobLogMapper.selectById(jobLogId);
    }

    @Override
    public void deleteJobLogByIds(List<Long> jobLogIds) {
        jobLogMapper.deleteBatchIds(jobLogIds);
    }

    @Override
    public void cleanJobLog() {
        jobLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
