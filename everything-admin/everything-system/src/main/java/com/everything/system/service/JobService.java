package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.Job;

import java.util.List;
import java.util.Map;

/**
 * 定时任务服务接口
 */
public interface JobService {

    Page<Job> pageList(Map<String, Object> query, int pageNum, int pageSize);

    Job getById(Long jobId);

    void insertJob(Job job);

    void updateJob(Job job);

    void deleteJobByIds(List<Long> jobIds);

    void pauseJob(Long jobId);

    void resumeJob(Long jobId);

    void runOnce(Long jobId);

    void initSchedule();
}
