package com.everything.system.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 测试定时任务
 * invoke_target 格式: testTask.run
 */
@Slf4j
@Component("testTask")
public class TestTask {

    public void run() {
        log.info("========== 测试定时任务执行成功 ========== {}", LocalDateTime.now());
    }
}
