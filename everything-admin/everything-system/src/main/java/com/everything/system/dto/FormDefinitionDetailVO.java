package com.everything.system.dto;

import com.everything.system.entity.SysFormDefinition;
import com.everything.system.entity.SysFormField;

import java.util.List;

/**
 * 表单定义详情 VO（包含定义信息和字段列表）
 */
public record FormDefinitionDetailVO(SysFormDefinition definition, List<SysFormField> fields) {
}
