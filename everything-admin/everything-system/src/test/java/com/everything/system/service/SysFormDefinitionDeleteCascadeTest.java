package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Menu;
import com.everything.system.entity.SysFormDefinition;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.mapper.SysFormDefinitionMapper;
import com.everything.system.mapper.SysFormFieldMapper;
import com.everything.system.service.impl.SysFormDefinitionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@DisplayName("SysFormDefinitionService deleteCascade 删除保护")
class SysFormDefinitionDeleteCascadeTest {

    private SysFormDefinitionServiceImpl definitionService;
    private SysFormDefinitionMapper definitionMapper;
    private SysFormFieldMapper fieldMapper;
    private SysFormDataMapper dataMapper;
    private MenuMapper menuMapper;

    @BeforeEach
    void setUp() {
        definitionMapper = mock(SysFormDefinitionMapper.class);
        fieldMapper = mock(SysFormFieldMapper.class);
        dataMapper = mock(SysFormDataMapper.class);
        menuMapper = mock(MenuMapper.class);
        definitionService = new SysFormDefinitionServiceImpl(fieldMapper, dataMapper, menuMapper);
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
    @DisplayName("删除表单：无菜单关联时成功删除")
    void deleteCascade_noMenuLink_success() {
        Long formId = 1L;
        SysFormDefinition definition = new SysFormDefinition();
        definition.setId(formId);
        definition.setFormKey("test_form");

        when(definitionMapper.selectById(formId)).thenReturn(definition);
        when(menuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());
        when(dataMapper.deleteByFormId(formId)).thenReturn(1);
        when(fieldMapper.deleteByFormId(formId)).thenReturn(2);
        when(definitionMapper.deleteById(formId)).thenReturn(1);

        definitionService.deleteCascade(formId);

        verify(dataMapper).deleteByFormId(formId);
        verify(fieldMapper).deleteByFormId(formId);
        verify(definitionMapper).deleteById(formId);
    }

    @Test
    @DisplayName("删除表单：表单不存在时正常执行删除")
    void deleteCascade_formNotFound_stillDeletes() {
        Long formId = 999L;

        when(definitionMapper.selectById(formId)).thenReturn(null);
        when(dataMapper.deleteByFormId(formId)).thenReturn(0);
        when(fieldMapper.deleteByFormId(formId)).thenReturn(0);
        when(definitionMapper.deleteById(formId)).thenReturn(0);

        definitionService.deleteCascade(formId);

        verify(dataMapper).deleteByFormId(formId);
        verify(fieldMapper).deleteByFormId(formId);
        verify(definitionMapper).deleteById(formId);
    }

    @Test
    @DisplayName("删除表单：有菜单关联时抛异常")
    void deleteCascade_hasMenuLink_throwsException() {
        Long formId = 1L;
        SysFormDefinition definition = new SysFormDefinition();
        definition.setId(formId);
        definition.setFormKey("employee_info");

        Menu linkedMenu = new Menu();
        linkedMenu.setId(10L);
        linkedMenu.setName("员工信息");
        linkedMenu.setFormKey("employee_info");

        when(definitionMapper.selectById(formId)).thenReturn(definition);
        when(menuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(linkedMenu));

        assertThatThrownBy(() -> definitionService.deleteCascade(formId))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("菜单")
                .hasMessageContaining("员工信息");

        // 不应执行删除操作
        verify(dataMapper, never()).deleteByFormId(anyLong());
        verify(fieldMapper, never()).deleteByFormId(anyLong());
        verify(definitionMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("删除表单：多个菜单关联时抛异常并列出所有菜单名")
    void deleteCascade_multipleMenuLinks_throwsException() {
        Long formId = 1L;
        SysFormDefinition definition = new SysFormDefinition();
        definition.setId(formId);
        definition.setFormKey("leave_request");

        Menu menu1 = new Menu();
        menu1.setId(10L);
        menu1.setName("请假申请");
        menu1.setFormKey("leave_request");

        Menu menu2 = new Menu();
        menu2.setId(11L);
        menu2.setName("请假入口");
        menu2.setFormKey("leave_request");

        when(definitionMapper.selectById(formId)).thenReturn(definition);
        when(menuMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(menu1, menu2));

        assertThatThrownBy(() -> definitionService.deleteCascade(formId))
                .isInstanceOf(ServiceException.class)
                .hasMessageContaining("请假申请")
                .hasMessageContaining("请假入口");
    }
}
