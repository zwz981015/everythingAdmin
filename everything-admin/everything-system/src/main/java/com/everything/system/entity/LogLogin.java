package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 登录日志实体
 */
@Data
@TableName("sys_log_login")
public class LogLogin implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private String loginType;

    private String ip;

    private String location;

    private String device;

    private Integer status;

    private String errorMsg;

    private Date loginTime;

    private Integer deleted;
}
