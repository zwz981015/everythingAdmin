package com.everything.common.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * Excel导入导出结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcelResultVO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 消息
     */
    private String message;

    /**
     * 总行数
     */
    private int totalRows;

    /**
     * 成功行数
     */
    private int successRows;

    /**
     * 失败行数
     */
    private int failRows;

    /**
     * 失败原因列表
     */
    private List<String> errors;

    public static ExcelResultVO success(int totalRows, int successRows) {
        return new ExcelResultVO(true, "导入成功", totalRows, successRows, 0, null);
    }

    public static ExcelResultVO success(int totalRows, int successRows, List<String> errors) {
        return new ExcelResultVO(true, "导入完成，部分数据存在错误", totalRows, successRows, totalRows - successRows, errors);
    }

    public static ExcelResultVO fail(String message, int totalRows, List<String> errors) {
        return new ExcelResultVO(false, message, totalRows, 0, totalRows, errors);
    }
}
