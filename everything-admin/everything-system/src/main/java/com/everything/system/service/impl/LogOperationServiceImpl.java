package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.LogOperation;
import com.everything.system.mapper.LogOperationMapper;
import com.everything.system.service.LogOperationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

/**
 * 操作日志服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogOperationServiceImpl implements LogOperationService {

    private final LogOperationMapper logOperationMapper;

    @Override
    public void saveLog(LogOperation log) {
        log.setOperationTime(new Date());
        logOperationMapper.insert(log);
    }

    @Override
    public IPage<LogOperation> page(int pageNum, int pageSize, String username, String operation, Integer status) {
        LambdaQueryWrapper<LogOperation> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            wrapper.like(LogOperation::getUsername, username);
        }
        if (operation != null && !operation.isBlank()) {
            wrapper.eq(LogOperation::getOperation, operation);
        }
        if (status != null) {
            wrapper.eq(LogOperation::getStatus, status);
        }
        wrapper.orderByDesc(LogOperation::getOperationTime);
        return logOperationMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 清理超过30天的操作日志
     * 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @Override
    public void cleanOldLogs() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -30);
        Date threshold = cal.getTime();

        LambdaQueryWrapper<LogOperation> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(LogOperation::getOperationTime, threshold);

        int deleted = logOperationMapper.delete(wrapper);
        log.info("清理操作日志: 删除 {} 条超过30天的记录", deleted);
    }
}
