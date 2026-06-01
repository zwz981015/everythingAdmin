package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.dto.FormDefinitionDetailVO;
import com.everything.system.entity.Menu;
import com.everything.system.entity.SysFormDefinition;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.service.SysFormDefinitionService;
import com.everything.system.service.SysFormFieldService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 自定义表单定义控制器
 */
@Tag(name = "自定义表单定义")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/form/definition")
public class SysFormDefinitionController {

    private final SysFormDefinitionService sysFormDefinitionService;
    private final SysFormFieldService sysFormFieldService;
    private final MenuMapper menuMapper;

    /**
     * 分页查询表单定义列表
     */
    @Operation(summary = "分页查询表单定义列表")
    @GetMapping("/page")
    @PreAuthorize("hasAuthority('system:form:definition:list')")
    public Result<com.baomidou.mybatisplus.extension.plugins.pagination.Page<SysFormDefinition>> page(
            @RequestParam(required = false) Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(sysFormDefinitionService.pageList(query, pageNum, pageSize));
    }

    /**
     * 获取表单定义详情
     */
    @Operation(summary = "获取表单定义详情")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:form:definition:query')")
    public Result<SysFormDefinition> getById(@PathVariable Long id) {
        return Result.success(sysFormDefinitionService.getById(id));
    }

    /**
     * 创建表单定义
     */
    @Operation(summary = "创建表单定义")
    @PostMapping
    @PreAuthorize("hasAuthority('system:form:definition:add')")
    public Result<Void> create(@RequestBody SysFormDefinition formDefinition) {
        if (formDefinition.getFormName() == null || formDefinition.getFormName().isBlank()) {
            return Result.error("表单名称不能为空");
        }
        if (formDefinition.getFormKey() == null || formDefinition.getFormKey().isBlank()) {
            return Result.error("表单标识不能为空");
        }
        if (!sysFormDefinitionService.isFormKeyUnique(formDefinition.getFormKey(), null)) {
            return Result.error("表单标识已存在");
        }
        sysFormDefinitionService.save(formDefinition);
        return Result.success();
    }

    /**
     * 更新表单定义
     */
    @Operation(summary = "更新表单定义")
    @PutMapping
    @PreAuthorize("hasAuthority('system:form:definition:edit')")
    public Result<Void> update(@RequestBody SysFormDefinition formDefinition) {
        if (formDefinition.getId() == null) {
            return Result.error("表单ID不能为空");
        }
        if (formDefinition.getFormName() != null && formDefinition.getFormName().isBlank()) {
            return Result.error("表单名称不能为空");
        }
        if (formDefinition.getFormKey() != null
                && !sysFormDefinitionService.isFormKeyUnique(formDefinition.getFormKey(), formDefinition.getId())) {
            return Result.error("表单标识已存在");
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<SysFormDefinition> wrapper =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        wrapper.eq("id", formDefinition.getId());
        if (formDefinition.getFormName() != null) {
            wrapper.set("form_name", formDefinition.getFormName());
        }
        if (formDefinition.getFormKey() != null) {
            wrapper.set("form_key", formDefinition.getFormKey());
        }
        if (formDefinition.getDescription() != null) {
            wrapper.set("description", formDefinition.getDescription());
        }
        if (formDefinition.getStatus() != null) {
            wrapper.set("status", formDefinition.getStatus());
        }
        if (formDefinition.getRemark() != null) {
            wrapper.set("remark", formDefinition.getRemark());
        }
        sysFormDefinitionService.update(wrapper);
        return Result.success();
    }

    /**
     * 删除表单定义（级联删除字段和数据）
     */
    @Operation(summary = "删除表单定义")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:form:definition:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        sysFormDefinitionService.deleteCascade(id);
        return Result.success();
    }

    /**
     * 获取表单完整信息（包含字段）
     */
    @Operation(summary = "获取表单完整信息")
    @GetMapping("/{id}/detail")
    @PreAuthorize("hasAuthority('system:form:definition:query')")
    public Result<FormDefinitionDetailVO> getDetail(@PathVariable Long id) {
        SysFormDefinition definition = sysFormDefinitionService.getById(id);
        List<SysFormField> fields = sysFormFieldService.listByFormId(id);
        return Result.success(new FormDefinitionDetailVO(definition, fields));
    }

    /**
     * 复制表单定义（包含字段）
     */
    @Operation(summary = "复制表单定义")
    @PostMapping("/{id}/duplicate")
    @PreAuthorize("hasAuthority('system:form:definition:add')")
    public Result<SysFormDefinition> duplicate(@PathVariable Long id) {
        return Result.success(sysFormDefinitionService.duplicate(id));
    }

    /**
     * 公开获取表单定义（按 formKey，仅返回启用的表单）
     */
    @Operation(summary = "公开获取表单定义")
    @GetMapping("/key/{formKey}")
    public Result<FormDefinitionDetailVO> getByKey(@PathVariable String formKey) {
        return Result.success(sysFormDefinitionService.getByKey(formKey));
    }

    /**
     * 获取模板列表（formKey 以 tpl_ 开头的表单）
     */
    @Operation(summary = "获取模板列表")
    @GetMapping("/templates")
    @PreAuthorize("hasAuthority('system:form:definition:list')")
    public Result<List<SysFormDefinition>> listTemplates() {
        return Result.success(sysFormDefinitionService.listTemplates());
    }

    /**
     * 获取表单关联的菜单
     */
    @Operation(summary = "获取表单关联的菜单")
    @GetMapping("/{id}/menu")
    @PreAuthorize("hasAuthority('system:form:definition:query')")
    public Result<Menu> getMenuByFormId(@PathVariable Long id) {
        SysFormDefinition definition = sysFormDefinitionService.getById(id);
        if (definition == null || definition.getFormKey() == null) {
            return Result.success((Menu) null);
        }
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Menu> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Menu>()
                        .eq(Menu::getFormKey, definition.getFormKey())
                        .eq(Menu::getDeleted, 0);
        Menu menu = menuMapper.selectOne(wrapper);
        return Result.success(menu);
    }
}
