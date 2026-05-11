package ${packageName}.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import ${packageName}.entity.${className};
import ${packageName}.mapper.${className}Mapper;
import ${packageName}.service.${className}Service;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * ${tableComment}服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ${className}ServiceImpl implements ${className}Service {

    private final ${className}Mapper ${camelClassName}Mapper;

    @Override
    public Page<${className}> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<${className}> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<${className}> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
<#if columns??>
<#list columns as column>
<#if column.isQuery?? && column.isQuery == "1">
            String ${column.javaField} = (String) query.get("${column.javaField}");
            if (${column.javaField} != null && !${column.javaField}.isBlank()) {
<#if column.queryType?? && column.queryType == "LIKE">
                wrapper.like(${className}::get${column.javaField?cap_first}, ${column.javaField});
<#else>
                wrapper.eq(${className}::get${column.javaField?cap_first}, ${column.javaField});
</#if>
            }
</#if>
</#list>
</#if>
        }

        wrapper.orderByDesc(${className}::getCreateTime);
        return ${camelClassName}Mapper.selectPage(page, wrapper);
    }

    @Override
    public ${className} getById(Long id) {
        ${className} ${camelClassName} = ${camelClassName}Mapper.selectById(id);
        if (${camelClassName} == null) {
            throw new ServiceException("${tableComment}不存在");
        }
        return ${camelClassName};
    }

    @Override
    @Transactional
    public void create(${className} ${camelClassName}) {
        ${camelClassName}Mapper.insert(${camelClassName});
    }

    @Override
    @Transactional
    public void update(${className} ${camelClassName}) {
        ${className} exist${className} = ${camelClassName}Mapper.selectById(${camelClassName}<#if pkColumn??>.${pkColumn.javaField}</#if>);
        if (exist${className} == null) {
            throw new ServiceException("${tableComment}不存在");
        }
        ${camelClassName}Mapper.updateById(${camelClassName});
    }

    @Override
    @Transactional
    public void delete(Long id) {
        ${className} ${camelClassName} = ${camelClassName}Mapper.selectById(id);
        if (${camelClassName} == null) {
            throw new ServiceException("${tableComment}不存在");
        }
        ${camelClassName}Mapper.deleteById(id);
    }
}
