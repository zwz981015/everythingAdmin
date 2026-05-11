package com.everything.system.quartz;

import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Job;
import org.quartz.*;

/**
 * 定时任务工具类
 */
public class ScheduleUtils {

    public static TriggerKey getTriggerKey(Long jobId, String jobGroup) {
        return TriggerKey.triggerKey(String.valueOf(jobId), jobGroup);
    }

    public static JobKey getJobKey(Long jobId, String jobGroup) {
        return JobKey.jobKey(String.valueOf(jobId), jobGroup);
    }

    public static void createScheduleJob(Scheduler scheduler, Job job) {
        try {
            Class<? extends org.quartz.Job> jobClass = job.getConcurrent() == 1
                    ? QuartzDisallowConcurrentExecution.class
                    : QuartzJob.class;

            Long jobId = job.getJobId();
            String jobGroup = job.getJobGroup();

            JobDetail jobDetail = JobBuilder.newJob(jobClass)
                    .withIdentity(getJobKey(jobId, jobGroup))
                    .build();

            CronScheduleBuilder cronScheduleBuilder = CronScheduleBuilder.cronSchedule(job.getCronExpression())
                    .withMisfireHandlingInstructionDoNothing();

            CronTrigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(getTriggerKey(jobId, jobGroup))
                    .withSchedule(cronScheduleBuilder)
                    .build();

            jobDetail.getJobDataMap().put("job", job);

            if (scheduler.checkExists(getJobKey(jobId, jobGroup))) {
                scheduler.rescheduleJob(getTriggerKey(jobId, jobGroup), trigger);
            } else {
                scheduler.scheduleJob(jobDetail, trigger);
            }

            if (job.getStatus() == 0) {
                pauseJob(scheduler, jobId, jobGroup);
            }
        } catch (SchedulerException e) {
            throw new ServiceException("创建定时任务失败: " + e.getMessage());
        }
    }

    public static void pauseJob(Scheduler scheduler, Long jobId, String jobGroup) {
        try {
            scheduler.pauseJob(getJobKey(jobId, jobGroup));
        } catch (SchedulerException e) {
            throw new ServiceException("暂停定时任务失败: " + e.getMessage());
        }
    }

    public static void resumeJob(Scheduler scheduler, Long jobId, String jobGroup) {
        try {
            scheduler.resumeJob(getJobKey(jobId, jobGroup));
        } catch (SchedulerException e) {
            throw new ServiceException("恢复定时任务失败: " + e.getMessage());
        }
    }

    public static void deleteJob(Scheduler scheduler, Long jobId, String jobGroup) {
        try {
            scheduler.deleteJob(getJobKey(jobId, jobGroup));
        } catch (SchedulerException e) {
            throw new ServiceException("删除定时任务失败: " + e.getMessage());
        }
    }

    public static void runOnce(Scheduler scheduler, Long jobId, String jobGroup) {
        try {
            scheduler.triggerJob(getJobKey(jobId, jobGroup));
        } catch (SchedulerException e) {
            throw new ServiceException("执行定时任务失败: " + e.getMessage());
        }
    }

    public static boolean isValidCron(String cronExpression) {
        return CronExpression.isValidExpression(cronExpression);
    }
}
