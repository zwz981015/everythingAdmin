package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.everything.system.entity.SysFormData;

import java.util.List;
import java.util.Map;

/**
 * 自定义表单数据服务接口
 */
public interface SysFormDataService extends IService<SysFormData> {

    /**
     * 分页查询表单数据列表
     */
    Page<SysFormData> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 批量删除表单数据
     */
    void batchDelete(List<Long> ids);

    /**
     * 校验表单数据是否符合字段定义
     * @param formId 表单ID
     * @param dataJson 表单数据JSON
     */
    void validateDataJson(Long formId, String dataJson);

    /**
     * 导出表单数据为 Excel（动态表头）
     * @param formId 表单ID（可为空，为空时导出所有表单数据）
     * @return xlsx 文件字节数组
     */
    byte[] exportToExcel(Long formId);
}
