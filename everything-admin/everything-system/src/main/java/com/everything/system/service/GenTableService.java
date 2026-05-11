package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.GenTable;

import java.util.List;
import java.util.Map;

/**
 * 代码生成服务接口
 */
public interface GenTableService {

    /**
     * 分页查询代码生成表列表
     */
    Page<GenTable> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 根据ID查询表信息
     */
    GenTable getById(Long tableId);

    /**
     * 查询数据库表列表
     */
    List<GenTable> selectDbTableList(Map<String, Object> query);

    /**
     * 根据表名查询表信息
     */
    GenTable selectDbTableByName(String tableName);

    /**
     * 导入表结构
     */
    void importGenTable(List<GenTable> tableList);

    /**
     * 更新表信息
     */
    void updateGenTable(GenTable genTable);

    /**
     * 删除表信息
     */
    void deleteGenTableByIds(List<Long> tableIds);

    /**
     * 预览代码
     */
    Map<String, String> previewCode(Long tableId);

    /**
     * 生成代码（下载zip）
     */
    byte[] downloadCode(String tableNames);

    /**
     * 同步数据库表结构
     */
    void synchDb(String tableName);
}
