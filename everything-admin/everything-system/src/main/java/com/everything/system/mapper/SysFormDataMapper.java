package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.SysFormData;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * 自定义表单数据Mapper
 */
@Mapper
public interface SysFormDataMapper extends BaseMapper<SysFormData> {

    /**
     * 根据表单ID删除所有数据
     */
    @Delete("DELETE FROM sys_form_data WHERE form_id = #{formId}")
    int deleteByFormId(Long formId);
}
