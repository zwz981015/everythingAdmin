package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.LogLogin;
import com.everything.system.mapper.LogLoginMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;

import java.util.Map;

/**
 * 登录日志服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogLoginService {

    private final LogLoginMapper logLoginMapper;

    /**
     * 记录登录
     */
    public void recordLogin(Long userId, String username, String ip, String location, String device, Integer status, String errorMsg) {
        LogLogin log = new LogLogin();
        log.setUserId(userId);
        log.setUsername(username);
        log.setLoginType("1");
        log.setIp(ip);
        log.setLocation(location);
        log.setDevice(device);
        log.setStatus(status);
        log.setErrorMsg(errorMsg);
        log.setLoginTime(new java.util.Date());
        logLoginMapper.insert(log);
    }

    /**
     * 分页查询
     */
    public IPage<LogLogin> page(int pageNum, int pageSize, String username, String status) {
        LambdaQueryWrapper<LogLogin> wrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isBlank()) {
            wrapper.like(LogLogin::getUsername, username);
        }
        if (status != null && !status.isBlank()) {
            wrapper.eq(LogLogin::getStatus, status);
        }
        wrapper.orderByDesc(LogLogin::getLoginTime);
        return logLoginMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 查询指定用户的登录日志
     */
    public IPage<LogLogin> pageByUserId(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<LogLogin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LogLogin::getUserId, userId);
        wrapper.orderByDesc(LogLogin::getLoginTime);
        return logLoginMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 清理超过7天的登录日志
     * 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanOldLogs() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -7);
        Date threshold = cal.getTime();

        LambdaQueryWrapper<LogLogin> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(LogLogin::getLoginTime, threshold);

        int deleted = logLoginMapper.delete(wrapper);
        log.info("清理登录日志: 删除 {} 条超过7天的记录", deleted);
    }
}
