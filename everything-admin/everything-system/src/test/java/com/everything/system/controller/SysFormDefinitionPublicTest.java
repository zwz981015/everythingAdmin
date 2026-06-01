package com.everything.system.controller;

import com.everything.common.exception.GlobalExceptionHandler;
import com.everything.common.exception.ServiceException;
import com.everything.system.dto.FormDefinitionDetailVO;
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

@DisplayName("SysFormDefinitionController 公开端点")
class SysFormDefinitionPublicTest {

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

    @Test
    @DisplayName("GET /system/form/definition/key/{formKey} 返回启用的表单定义和字段")
    void getByKey_enabledForm_returnsDetail() throws Exception {
        SysFormDefinition definition = new SysFormDefinition();
        definition.setId(1L);
        definition.setFormName("请假申请");
        definition.setFormKey("leave_request");
        definition.setStatus(1);

        List<SysFormField> fields = List.of(
                createField(1L, "name", "姓名", "input"),
                createField(1L, "reason", "原因", "textarea")
        );

        when(sysFormDefinitionService.getByKey("leave_request"))
                .thenReturn(new FormDefinitionDetailVO(definition, fields));

        mockMvc.perform(get("/system/form/definition/key/leave_request"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.definition.formName").value("请假申请"))
                .andExpect(jsonPath("$.data.definition.formKey").value("leave_request"))
                .andExpect(jsonPath("$.data.fields.length()").value(2))
                .andExpect(jsonPath("$.data.fields[0].fieldLabel").value("姓名"));

        verify(sysFormDefinitionService).getByKey("leave_request");
    }

    @Test
    @DisplayName("GET /system/form/definition/key/{formKey} 表单不存在返回错误")
    void getByKey_notFound_returnsError() throws Exception {
        when(sysFormDefinitionService.getByKey("nonexistent"))
                .thenThrow(new ServiceException("表单不存在或已停用"));

        mockMvc.perform(get("/system/form/definition/key/nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.message").value("表单不存在或已停用"));
    }

    private SysFormField createField(Long formId, String fieldName, String fieldLabel, String fieldType) {
        SysFormField field = new SysFormField();
        field.setFormId(formId);
        field.setFieldName(fieldName);
        field.setFieldLabel(fieldLabel);
        field.setFieldType(fieldType);
        return field;
    }
}
