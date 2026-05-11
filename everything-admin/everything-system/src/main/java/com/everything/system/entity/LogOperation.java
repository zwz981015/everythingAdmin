package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志实体
 */
@Data
@TableName("sys_log_operation")
public class LogOperation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String operation;

    private String method;

    private String requestUrl;

    private String requestMethod;

    private String requestParams;

    private String responseData;

    private String ip;

    private String location;

    private Integer status;

    private String errorMsg;

    private Date operationTime;
}
