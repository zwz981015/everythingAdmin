package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

/**
 * 代码生成业务表字段实体
 */
@Data
@TableName("gen_table_column")
public class GenTableColumn implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long columnId;

    private Long tableId;

    private String columnName;

    private String columnComment;

    private String columnType;

    private String javaType;

    private String javaField;

    private String isPk;

    private String isIncrement;

    private String isRequired;

    private String isInsert;

    private String isEdit;

    private String isList;

    private String isQuery;

    private String queryType;

    private String htmlType;

    private String dictType;

    private Integer sort;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    private String remark;

    @TableLogic
    private Integer deleted;

    /** 数据库列Key（PRI等），非持久化字段 */
    @TableField(exist = false)
    private String columnKey;

    /** 数据库Extra信息（auto_increment等），非持久化字段 */
    @TableField(exist = false)
    private String extra;
}
