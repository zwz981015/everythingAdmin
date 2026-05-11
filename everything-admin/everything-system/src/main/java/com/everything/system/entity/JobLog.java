package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 定时任务日志实体
 */
@Data
@TableName("sys_job_log")
public class JobLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 任务日志ID */
    @TableId(type = IdType.AUTO)
    private Long jobLogId;

    /** 任务ID */
    private Long jobId;

    /** 任务名称 */
    private String jobName;

    /** 任务组名 */
    private String jobGroup;

    /** 调用目标字符串 */
    private String invokeTarget;

    /** 日志信息 */
    private String jobMessage;

    /** 执行状态（0失败 1正常） */
    private Integer status;

    /** 异常信息 */
    private String exceptionInfo;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date stopTime;

    /** 创建时间 */
    private Date createTime;
}
