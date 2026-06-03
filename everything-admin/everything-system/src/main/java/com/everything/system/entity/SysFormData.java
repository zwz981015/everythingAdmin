package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 自定义表单数据实体
 */
@Data
@TableName("sys_form_data")
public class SysFormData implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 表单ID
     */
    private Long formId;

    /**
     * 表单数据（JSON格式）
     */
    private String dataJson;

    /**
     * 提交者ID
     */
    private Long submitterId;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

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
