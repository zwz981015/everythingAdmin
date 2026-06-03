package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.SysFormField;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 自定义表单字段Mapper
 */
@Mapper
public interface SysFormFieldMapper extends BaseMapper<SysFormField> {

    /**
     * 根据表单ID查询字段列表
     */
    @Select("SELECT * FROM sys_form_field WHERE form_id = #{formId} AND deleted = 0 ORDER BY sort_order ASC")
    List<SysFormField> selectByFormId(Long formId);

    /**
     * 根据表单ID删除所有字段
     */
    @Delete("DELETE FROM sys_form_field WHERE form_id = #{formId}")
    int deleteByFormId(Long formId);
}
