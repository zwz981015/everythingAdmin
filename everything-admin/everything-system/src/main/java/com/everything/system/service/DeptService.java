package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.ExcelResultVO;
import com.everything.system.entity.Dept;
import com.everything.system.model.excel.DeptExcelModel;

import java.io.InputStream;
import java.util.List;

/**
 * 部门服务接口
 */
public interface DeptService {

    /**
     * 获取部门树形列表
     */
    List<Dept> treeList();

    /**
     * 分页查询部门列表
     */
    Page<Dept> pageList(java.util.Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 根据ID查询
     */
    Dept getById(Long id);

    /**
     * 新增部门
     */
    void add(Dept dept);

    /**
     * 更新部门
     */
    void update(Dept dept);

    /**
     * 删除部门
     */
    void delete(Long id);

    /**
     * 导出部门列表
     */
    List<DeptExcelModel> exportDepts();

    /**
     * 导入部门列表
     */
    ExcelResultVO importDepts(InputStream inputStream);
}
