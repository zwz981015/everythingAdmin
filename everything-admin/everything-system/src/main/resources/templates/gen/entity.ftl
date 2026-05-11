package ${packageName}.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * ${tableComment}
 */
@Data
@TableName("${tableName}")
public class ${className} implements Serializable {
    private static final long serialVersionUID = 1L;

<#if columns??>
<#list columns as column>
    /** ${column.columnComment!} */
<#if column.isPk?? && column.isPk == "1">
    @TableId(type = IdType.AUTO)
</#if>
    private ${column.javaType} ${column.javaField};

</#list>
</#if>
}
