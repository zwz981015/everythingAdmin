package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.JobLog;

import java.util.List;
import java.util.Map;

/**
 * 定时任务日志服务接口
 */
public interface JobLogService {

    Page<JobLog> pageList(Map<String, Object> query, int pageNum, int pageSize);

    JobLog getById(Long jobLogId);

    void deleteJobLogByIds(List<Long> jobLogIds);

    void cleanJobLog();
}
