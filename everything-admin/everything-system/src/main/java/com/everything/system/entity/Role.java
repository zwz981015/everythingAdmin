package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 角色实体
 */
@Data
@TableName("sys_role")
public class Role implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String code;

    private String description;

    /**
     * 数据范围: 1=全部, 2=本部门, 3=本部门及以下, 4=仅本人, 5=自定义
     */
    private Integer dataScope;

    private Integer sort;

    private Integer status;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    @TableLogic
    private Integer deleted;
}
