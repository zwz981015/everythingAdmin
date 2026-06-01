package com.everything.system.service;

import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysFormDefinition;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.mapper.SysFormDefinitionMapper;
import com.everything.system.mapper.SysFormFieldMapper;
import com.everything.system.service.impl.SysFormDefinitionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("SysFormDefinitionService duplicate 复制表单")
class SysFormDefinitionServiceDuplicateTest {

    private SysFormDefinitionServiceImpl definitionService;
    private SysFormDefinitionMapper definitionMapper;
    private SysFormFieldMapper fieldMapper;
    private SysFormDataMapper dataMapper;

    @BeforeEach
    void setUp() {
        definitionMapper = mock(SysFormDefinitionMapper.class);
        fieldMapper = mock(SysFormFieldMapper.class);
        dataMapper = mock(SysFormDataMapper.class);
        definitionService = new SysFormDefinitionServiceImpl(fieldMapper, dataMapper, mock(MenuMapper.class));
        // 注入 baseMapper
        try {
            var mapperField = com.baomidou.mybatisplus.extension.service.impl.ServiceImpl.class.getDeclaredField("baseMapper");
            mapperField.setAccessible(true);
            mapperField.set(definitionService, definitionMapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("复制表单：成功复制定义和字段")
    void duplicate_success() {
        Long sourceId = 1L;
        SysFormDefinition source = createDefinition(sourceId, "员工信息表", "employee_info");

        List<SysFormField> sourceFields = List.of(
                createField(null, "name", "input", 1),
                createField(null, "age", "number", 2),
                createField(null, "department", "select", 3)
        );

        when(definitionMapper.selectById(sourceId)).thenReturn(source);
        when(fieldMapper.selectList(any())).thenReturn(sourceFields);
        when(definitionMapper.insert(any(SysFormDefinition.class))).thenAnswer(invocation -> {
            SysFormDefinition def = invocation.getArgument(0);
            def.setId(100L);
            return 1;
        });

        SysFormDefinition result = definitionService.duplicate(sourceId);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getFormName()).isEqualTo("员工信息表_副本");
        assertThat(result.getFormKey()).contains("employee_info_copy_");

        // 验证字段被批量插入，formId 指向新表单
        verify(fieldMapper, times(3)).insert(argThat(field -> field.getFormId() == 100L && field.getId() == null));
    }

    @Test
    @DisplayName("复制表单：源表单不存在抛异常")
    void duplicate_sourceNotFound() {
        when(definitionMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> definitionService.duplicate(999L))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("源表单不存在");
    }

    @Test
    @DisplayName("复制表单：无字段时仍能复制定义")
    void duplicate_noFields() {
        Long sourceId = 1L;
        SysFormDefinition source = createDefinition(sourceId, "空表单", "empty_form");

        when(definitionMapper.selectById(sourceId)).thenReturn(source);
        when(fieldMapper.selectList(any())).thenReturn(List.of());
        when(definitionMapper.insert(any(SysFormDefinition.class))).thenAnswer(invocation -> {
            SysFormDefinition def = invocation.getArgument(0);
            def.setId(200L);
            return 1;
        });

        SysFormDefinition result = definitionService.duplicate(sourceId);

        assertThat(result.getId()).isEqualTo(200L);
        assertThat(result.getFormName()).isEqualTo("空表单_副本");

        // 无字段插入调用
        verify(fieldMapper, never()).insert(any(SysFormField.class));
    }

    @Test
    @DisplayName("复制表单：formKey 确保唯一")
    void duplicate_formKeyIsUnique() {
        Long sourceId = 1L;
        SysFormDefinition source = createDefinition(sourceId, "测试", "test_form");

        when(definitionMapper.selectById(sourceId)).thenReturn(source);
        when(fieldMapper.selectList(any())).thenReturn(List.of());
        when(definitionMapper.insert(any(SysFormDefinition.class))).thenAnswer(invocation -> {
            SysFormDefinition def = invocation.getArgument(0);
            def.setId(300L);
            return 1;
        });

        SysFormDefinition result = definitionService.duplicate(sourceId);

        // formKey 应该包含 source key + _copy_ 后缀
        assertThat(result.getFormKey()).startsWith("test_form_copy_");
        assertThat(result.getFormKey()).isNotEqualTo("test_form");
    }

    private SysFormDefinition createDefinition(Long id, String formName, String formKey) {
        SysFormDefinition def = new SysFormDefinition();
        def.setId(id);
        def.setFormName(formName);
        def.setFormKey(formKey);
        def.setStatus(1);
        return def;
    }

    private SysFormField createField(Long formId, String fieldName, String fieldType, int sortOrder) {
        SysFormField field = new SysFormField();
        field.setFormId(formId);
        field.setFieldName(fieldName);
        field.setFieldLabel(fieldName);
        field.setFieldType(fieldType);
        field.setSortOrder(sortOrder);
        return field;
    }
}
