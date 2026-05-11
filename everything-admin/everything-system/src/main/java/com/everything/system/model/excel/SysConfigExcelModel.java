package com.everything.system.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SysConfigExcelModel {

    @ExcelProperty("配置键名")
    @ColumnWidth(25)
    private String configKey;

    @ExcelProperty("配置值")
    @ColumnWidth(30)
    private String configValue;

    @ExcelProperty("配置类型")
    @ColumnWidth(15)
    private String configType;

    @ExcelProperty("配置分组")
    @ColumnWidth(20)
    private String configGroup;

    @ExcelProperty("描述")
    @ColumnWidth(30)
    private String description;

    @ExcelProperty("状态(0禁用1启用)")
    @ColumnWidth(20)
    private Integer status;
}
