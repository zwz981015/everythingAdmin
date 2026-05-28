package com.everything.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.everything.system.entity.SysFormField;

import java.util.List;

/**
 * 自定义表单字段服务接口
 */
public interface SysFormFieldService extends IService<SysFormField> {

    /**
     * 根据表单ID查询字段列表
     */
    List<SysFormField> listByFormId(Long formId);

    /**
     * 统计指定表单已提交的数据条数
     */
    long countDataByFormId(Long formId);
}
