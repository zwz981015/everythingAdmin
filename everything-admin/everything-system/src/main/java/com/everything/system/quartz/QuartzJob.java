package com.everything.system.quartz;

import com.everything.system.entity.JobLog;
import com.everything.system.mapper.JobLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Date;

/**
 * Quartz Job 执行实现
 * 通过反射调用 Spring Bean 的方法
 */
@Slf4j
@Component
public class QuartzJob extends QuartzJobBean {

    @Autowired
    private JobLogMapper jobLogMapper;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        com.everything.system.entity.Job job = (com.everything.system.entity.Job) context.getMergedJobDataMap().get("job");

        JobLog jobLog = new JobLog();
        jobLog.setJobId(job.getJobId());
        jobLog.setJobName(job.getJobName());
        jobLog.setJobGroup(job.getJobGroup());
        jobLog.setInvokeTarget(job.getInvokeTarget());
        jobLog.setStartTime(new Date());

        try {
            invokeTarget(job);
            jobLog.setStatus(1);
            jobLog.setJobMessage(job.getJobName() + " 执行成功");
        } catch (Exception e) {
            jobLog.setStatus(0);
            jobLog.setJobMessage(job.getJobName() + " 执行失败");
            jobLog.setExceptionInfo(truncate(e.getMessage(), 2000));
            log.error("定时任务执行异常: {}", job.getJobName(), e);
        } finally {
            jobLog.setStopTime(new Date());
            jobLogMapper.insert(jobLog);
        }
    }

    /**
     * 通过反射调用目标方法
     * invoke_target 格式: beanName.methodName 或 beanName.methodName(param1,param2)
     */
    private void invokeTarget(com.everything.system.entity.Job job) throws Exception {
        String invokeTarget = job.getInvokeTarget();
        String beanName;
        String methodName;
        String params = null;

        int methodStart = invokeTarget.indexOf(".");
        int paramStart = invokeTarget.indexOf("(");

        if (paramStart > 0) {
            beanName = invokeTarget.substring(0, methodStart);
            methodName = invokeTarget.substring(methodStart + 1, paramStart);
            params = invokeTarget.substring(paramStart + 1, invokeTarget.length() - 1);
        } else {
            beanName = invokeTarget.substring(0, methodStart);
            methodName = invokeTarget.substring(methodStart + 1);
        }

        Object bean = com.everything.common.util.SpringUtils.getBean(beanName);

        if (params != null && !params.isEmpty()) {
            String[] paramArray = params.split(",");
            Class<?>[] paramTypes = new Class[paramArray.length];
            Object[] paramValues = new Object[paramArray.length];
            for (int i = 0; i < paramArray.length; i++) {
                paramTypes[i] = String.class;
                paramValues[i] = paramArray[i].trim();
            }
            Method method = bean.getClass().getDeclaredMethod(methodName, paramTypes);
            method.invoke(bean, paramValues);
        } else {
            Method method = bean.getClass().getDeclaredMethod(methodName);
            method.invoke(bean);
        }
    }

    private String truncate(String str, int maxLength) {
        if (str == null) {
            return null;
        }
        return str.length() > maxLength ? str.substring(0, maxLength) : str;
    }
}
