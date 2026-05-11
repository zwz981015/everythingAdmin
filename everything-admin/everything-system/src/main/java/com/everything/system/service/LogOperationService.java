package com.everything.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.everything.system.entity.LogOperation;

/**
 * 操作日志服务接口
 */
public interface LogOperationService {

    /**
     * 保存操作日志
     */
    void saveLog(LogOperation log);

    /**
     * 分页查询操作日志
     */
    IPage<LogOperation> page(int pageNum, int pageSize, String username, String operation, Integer status);

    /**
     * 清理超过30天的操作日志
     */
    void cleanOldLogs();
}
