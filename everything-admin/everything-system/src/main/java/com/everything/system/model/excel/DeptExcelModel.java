package com.everything.system.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 部门Excel导入导出模型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeptExcelModel {

    @ExcelProperty("部门名称")
    @ColumnWidth(20)
    private String name;

    @ExcelProperty("部门编码")
    @ColumnWidth(20)
    private String code;

    @ExcelProperty("上级部门ID")
    @ColumnWidth(20)
    private Long parentId;

    @ExcelProperty("负责人")
    @ColumnWidth(15)
    private String leader;

    @ExcelProperty("联系电话")
    @ColumnWidth(20)
    private String phone;

    @ExcelProperty("邮箱")
    @ColumnWidth(30)
    private String email;

    @ExcelProperty("排序")
    @ColumnWidth(10)
    private Integer sort;

    @ExcelProperty("状态(0禁用1启用)")
    @ColumnWidth(20)
    private Integer status;
}
