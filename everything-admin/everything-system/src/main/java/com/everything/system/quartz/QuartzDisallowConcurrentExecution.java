package com.everything.system.quartz;

import org.quartz.DisallowConcurrentExecution;
import org.springframework.stereotype.Component;

/**
 * 定时任务不允许并发执行
 */
@Component
@DisallowConcurrentExecution
public class QuartzDisallowConcurrentExecution extends QuartzJob {
}
