package com.everything.system.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色Excel导入导出模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleExcelModel {

    @ExcelProperty("角色名称")
    @ColumnWidth(20)
    private String name;

    @ExcelProperty("角色编码")
    @ColumnWidth(20)
    private String code;

    @ExcelProperty("描述")
    @ColumnWidth(30)
    private String description;

    @ExcelProperty("排序")
    @ColumnWidth(10)
    private Integer sort;

    @ExcelProperty("状态(0禁用1启用)")
    @ColumnWidth(20)
    private Integer status;
}
