package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 定时任务实体
 */
@Data
@TableName("sys_job")
public class Job implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    @TableId(type = IdType.AUTO)
    private Long jobId;

    /** 任务名称 */
    private String jobName;

    /** 任务组名 */
    private String jobGroup;

    /** 调用目标字符串 */
    private String invokeTarget;

    /** cron执行表达式 */
    private String cronExpression;

    /** 计划执行错误策略（1立即执行 2执行一次 3放弃执行） */
    private String misfirePolicy;

    /** 是否并发执行（0允许 1禁止） */
    private Integer concurrent;

    /** 状态（0暂停 1正常） */
    private Integer status;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    private Date createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    private Date updateTime;

    /** 备注信息 */
    private String remark;

    /** 是否删除 */
    @TableLogic
    private Integer deleted;
}
