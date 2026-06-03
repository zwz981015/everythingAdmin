package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自定义表单定义实体
 */
@Data
@TableName("sys_form_definition")
public class SysFormDefinition implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 表单名称
     */
    private String formName;

    /**
     * 表单标识（唯一）
     */
    private String formKey;

    /**
     * 表单描述
     */
    private String description;

    /**
     * 状态：1正常，0禁用
     */
    private Integer status;

    /**
     * 创建者
     */
    @TableField("create_by")
    private String createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新者
     */
    @TableField("update_by")
    private String updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 删除标志：0未删除，1已删除
     */
    @TableLogic
    private Integer deleted;
}
