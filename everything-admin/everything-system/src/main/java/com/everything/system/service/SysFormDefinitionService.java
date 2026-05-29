package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.everything.system.dto.FormDefinitionDetailVO;
import com.everything.system.entity.SysFormDefinition;

import java.util.List;
import java.util.Map;

/**
 * 自定义表单定义服务接口
 */
public interface SysFormDefinitionService extends IService<SysFormDefinition> {

    /**
     * 分页查询表单定义列表
     */
    Page<SysFormDefinition> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 级联删除表单定义（同步删除字段和数据）
     */
    void deleteCascade(Long id);

    /**
     * 检查表单标识是否唯一
     * @return true 如果唯一
     */
    boolean isFormKeyUnique(String formKey, Long excludeId);

    /**
     * 复制表单定义（含字段）
     * @return 新表单定义
     */
    SysFormDefinition duplicate(Long id);

    /**
     * 按 formKey 获取启用的表单（含字段），仅返回 status=1
     * @throws com.everything.common.exception.ServiceException 表单不存在或已停用
     */
    FormDefinitionDetailVO getByKey(String formKey);

    /**
     * 获取模板列表（formKey 以 tpl_ 开头）
     */
    List<SysFormDefinition> listTemplates();
}
