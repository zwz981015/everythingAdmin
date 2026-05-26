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
}
