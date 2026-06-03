package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自定义表单字段实体
 */
@Data
@TableName("sys_form_field")
public class SysFormField implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 归属表单ID
     */
    private Long formId;

    /**
     * 字段名称
     */
    private String fieldName;

    /**
     * 字段标签（显示名称）
     */
    private String fieldLabel;

    /**
     * 字段类型：input,select,radio,checkbox,textarea,date,datetime,number,file等
     */
    private String fieldType;

    /**
     * 排序
     */
    private Integer sortOrder;

    /**
     * 是否必填：1是，0否
     */
    private Integer required;

    /**
     * 选项配置（JSON格式）
     */
    private String options;

    /**
     * 验证规则
     */
    private String validationRules;

    /**
     * 占位提示
     */
    private String placeholder;

    /**
     * 默认值
     */
    private String defaultValue;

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
     * 删除标志：0未删除，1已删除
     */
    @TableLogic
    private Integer deleted;
}
