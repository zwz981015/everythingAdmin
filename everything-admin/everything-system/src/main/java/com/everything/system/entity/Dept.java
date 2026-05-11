package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 部门实体
 */
@Data
@TableName("sys_dept")
public class Dept implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long parentId;

    private String name;

    private String code;

    private String leader;

    private String leaderName;

    private String phone;

    private String email;

    private Integer sort;

    private Integer status;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private List<Dept> children = new ArrayList<>();
}
