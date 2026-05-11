package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.everything.common.result.ExcelResultVO;
import com.everything.system.entity.SysConfig;
import com.everything.system.model.excel.SysConfigExcelModel;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 系统配置服务接口
 */
public interface SysConfigService extends IService<SysConfig> {

    /**
     * 分页查询配置列表
     */
    Page<SysConfig> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 根据key获取配置值
     */
    String getByKey(String key);

    /**
     * 根据key更新配置值
     */
    void updateValue(String key, String value);

    /**
     * 获取所有系统配置
     */
    Map<String, String> getAllConfigs();

    /**
     * 导出配置列表
     */
    List<SysConfigExcelModel> exportConfigs();

    /**
     * 导入配置列表
     */
    ExcelResultVO importConfigs(InputStream inputStream);
}
