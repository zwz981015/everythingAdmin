package com.everything.system.service;

import java.util.List;

/**
 * 通用导出服务接口
 */
public interface ExportService {

    /**
     * 导出数据为Excel字节数组
     *
     * @param data      数据列表
     * @param headClass Excel表头模型类
     * @param sheetName 工作表名称
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(List<?> data, Class<?> headClass, String sheetName);
}
