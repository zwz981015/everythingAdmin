package com.everything.system.controller;

import com.everything.common.exception.GlobalExceptionHandler;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysFormDefinition;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.service.SysFormDefinitionService;
import com.everything.system.service.SysFormFieldService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("SysFormDefinitionController 表单定义控制器")
class SysFormDefinitionControllerTest {

    private MockMvc mockMvc;
    private SysFormDefinitionService sysFormDefinitionService;
    private SysFormFieldService sysFormFieldService;
    private MenuMapper menuMapper;

    @BeforeEach
    void setUp() {
        sysFormDefinitionService = mock(SysFormDefinitionService.class);
        sysFormFieldService = mock(SysFormFieldService.class);
        menuMapper = mock(MenuMapper.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new SysFormDefinitionController(sysFormDefinitionService, sysFormFieldService, menuMapper))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ===== duplicate 端点测试 =====

    @Test
    @DisplayName("POST /system/form/definition/{id}/duplicate 复制表单成功返回新表单")
    void duplicate_success() throws Exception {
        SysFormDefinition original = new SysFormDefinition();
        original.setId(1L);
        original.setFormName("员工信息表");
        original.setFormKey("employee_info");

        SysFormDefinition duplicated = new SysFormDefinition();
        duplicated.setId(100L);
        duplicated.setFormName("员工信息表_副本");
        duplicated.setFormKey("employee_info_copy_1");

        List<SysFormField> copiedFields = List.of(
                createField(100L, "name", "input"),
                createField(100L, "age", "number")
        );

        when(sysFormDefinitionService.duplicate(1L)).thenReturn(duplicated);
        when(sysFormFieldService.listByFormId(100L)).thenReturn(copiedFields);

        mockMvc.perform(post("/system/form/definition/1/duplicate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.formName").value("员工信息表_副本"));

        verify(sysFormDefinitionService).duplicate(1L);
    }

    @Test
    @DisplayName("POST /system/form/definition/{id}/duplicate 源表单不存在返回错误")
    void duplicate_sourceNotFound() throws Exception {
        when(sysFormDefinitionService.duplicate(999L))
                .thenThrow(new ServiceException("源表单不存在"));

        mockMvc.perform(post("/system/form/definition/999/duplicate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("源表单不存在"));
    }

    @Test
    @DisplayName("POST /system/form/definition/{id}/duplicate 验证调用 duplicate 方法")
    void duplicate_callsServiceMethod() throws Exception {
        SysFormDefinition duplicated = new SysFormDefinition();
        duplicated.setId(100L);
        duplicated.setFormName("测试_副本");
        duplicated.setFormKey("test_copy_1");

        when(sysFormDefinitionService.duplicate(eq(5L))).thenReturn(duplicated);

        mockMvc.perform(post("/system/form/definition/5/duplicate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(sysFormDefinitionService).duplicate(eq(5L));
    }

    private SysFormField createField(Long formId, String fieldName, String fieldType) {
        SysFormField field = new SysFormField();
        field.setFormId(formId);
        field.setFieldName(fieldName);
        field.setFieldLabel(fieldName);
        field.setFieldType(fieldType);
        return field;
    }
}
