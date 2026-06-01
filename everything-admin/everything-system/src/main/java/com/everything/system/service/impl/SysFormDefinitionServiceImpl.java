package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.everything.common.exception.ServiceException;
import com.everything.system.dto.FormDefinitionDetailVO;
import com.everything.system.entity.SysFormDefinition;
import com.everything.system.entity.SysFormField;
import com.everything.system.entity.Menu;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.mapper.SysFormDefinitionMapper;
import com.everything.system.mapper.SysFormFieldMapper;
import com.everything.system.service.SysFormDefinitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysFormDefinitionServiceImpl extends ServiceImpl<SysFormDefinitionMapper, SysFormDefinition> implements SysFormDefinitionService {

    private final SysFormFieldMapper sysFormFieldMapper;
    private final SysFormDataMapper sysFormDataMapper;
    private final MenuMapper menuMapper;

    @Override
    public Page<SysFormDefinition> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<SysFormDefinition> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysFormDefinition> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
            String formName = (String) query.get("formName");
            String formKey = (String) query.get("formKey");
            Integer status = query.get("status") != null ? Integer.parseInt(query.get("status").toString()) : null;

            if (formName != null && !formName.isBlank()) {
                wrapper.like(SysFormDefinition::getFormName, formName);
            }
            if (formKey != null && !formKey.isBlank()) {
                wrapper.eq(SysFormDefinition::getFormKey, formKey);
            }
            if (status != null) {
                wrapper.eq(SysFormDefinition::getStatus, status);
            }
        }

        wrapper.orderByDesc(SysFormDefinition::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCascade(Long id) {
        // 删除前检查是否有菜单关联此表单
        SysFormDefinition definition = getBaseMapper().selectById(id);
        if (definition != null && definition.getFormKey() != null) {
            LambdaQueryWrapper<Menu> menuWrapper = new LambdaQueryWrapper<>();
            menuWrapper.eq(Menu::getFormKey, definition.getFormKey());
            List<Menu> linkedMenus = menuMapper.selectList(menuWrapper);
            if (!linkedMenus.isEmpty()) {
                String menuNames = linkedMenus.stream()
                        .map(Menu::getName)
                        .collect(Collectors.joining("、"));
                throw new ServiceException("该表单已关联菜单【" + menuNames + "】，请先删除关联菜单后再删除表单");
            }
        }

        log.info("Cascade deleting form definition id={}", id);
        sysFormDataMapper.deleteByFormId(id);
        sysFormFieldMapper.deleteByFormId(id);
        getBaseMapper().deleteById(id);
    }

    @Override
    public boolean isFormKeyUnique(String formKey, Long excludeId) {
        LambdaQueryWrapper<SysFormDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFormDefinition::getFormKey, formKey);
        if (excludeId != null) {
            wrapper.ne(SysFormDefinition::getId, excludeId);
        }
        return this.count(wrapper) == 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysFormDefinition duplicate(Long id) {
        // 1. 加载源定义
        SysFormDefinition source = this.getById(id);
        if (source == null) {
            throw new ServiceException("源表单不存在");
        }

        // 2. 复制定义
        SysFormDefinition copy = new SysFormDefinition();
        copy.setFormName(source.getFormName() + "_副本");
        copy.setFormKey(source.getFormKey() + "_copy_" + System.currentTimeMillis());
        copy.setDescription(source.getDescription());
        copy.setStatus(source.getStatus());
        this.save(copy);

        // 3. 复制字段
        LambdaQueryWrapper<SysFormField> fieldWrapper = new LambdaQueryWrapper<>();
        fieldWrapper.eq(SysFormField::getFormId, id);
        fieldWrapper.orderByAsc(SysFormField::getSortOrder);
        List<SysFormField> sourceFields = sysFormFieldMapper.selectList(fieldWrapper);

        for (SysFormField sourceField : sourceFields) {
            SysFormField fieldCopy = new SysFormField();
            fieldCopy.setFormId(copy.getId());
            fieldCopy.setFieldName(sourceField.getFieldName());
            fieldCopy.setFieldLabel(sourceField.getFieldLabel());
            fieldCopy.setFieldType(sourceField.getFieldType());
            fieldCopy.setSortOrder(sourceField.getSortOrder());
            fieldCopy.setRequired(sourceField.getRequired());
            fieldCopy.setOptions(sourceField.getOptions());
            fieldCopy.setValidationRules(sourceField.getValidationRules());
            fieldCopy.setPlaceholder(sourceField.getPlaceholder());
            fieldCopy.setDefaultValue(sourceField.getDefaultValue());
            sysFormFieldMapper.insert(fieldCopy);
        }

        log.info("Duplicated form id={} → new form id={} with {} fields", id, copy.getId(), sourceFields.size());
        return copy;
    }

    @Override
    public FormDefinitionDetailVO getByKey(String formKey) {
        LambdaQueryWrapper<SysFormDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFormDefinition::getFormKey, formKey)
                .eq(SysFormDefinition::getStatus, 1);
        SysFormDefinition definition = this.getOne(wrapper);
        if (definition == null) {
            throw new ServiceException("表单不存在或已停用");
        }
        List<SysFormField> fields = sysFormFieldMapper.selectList(
                new LambdaQueryWrapper<SysFormField>()
                        .eq(SysFormField::getFormId, definition.getId())
                        .orderByAsc(SysFormField::getSortOrder));
        return new FormDefinitionDetailVO(definition, fields);
    }

    @Override
    public List<SysFormDefinition> listTemplates() {
        LambdaQueryWrapper<SysFormDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(SysFormDefinition::getFormKey, "tpl_")
                .orderByDesc(SysFormDefinition::getCreateTime);
        return this.list(wrapper);
    }
}
