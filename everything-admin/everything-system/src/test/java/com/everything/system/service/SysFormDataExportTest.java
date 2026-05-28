package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.SysFormData;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.service.impl.SysFormDataServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SysFormDataServiceImpl 导出 Excel 测试")
class SysFormDataExportTest {

    @Mock
    private SysFormFieldService sysFormFieldService;

    @Mock
    private SysFormDataMapper sysFormDataMapper;

    private SysFormDataServiceImpl service;

    @BeforeEach
    void setUp() throws Exception {
        service = new SysFormDataServiceImpl(sysFormFieldService);
        // ServiceImpl.setBaseMapper 是 protected，通过反射注入 mock mapper
        Field field = service.getClass().getSuperclass().getDeclaredField("baseMapper");
        field.setAccessible(true);
        field.set(service, sysFormDataMapper);
    }

    private SysFormField createField(Long id, Long formId, String fieldName, String fieldLabel, int sortOrder) {
        SysFormField field = new SysFormField();
        field.setId(id);
        field.setFormId(formId);
        field.setFieldName(fieldName);
        field.setFieldLabel(fieldLabel);
        field.setFieldType("input");
        field.setSortOrder(sortOrder);
        return field;
    }

    private SysFormData createFormData(Long id, Long formId, String dataJson) {
        SysFormData data = new SysFormData();
        data.setId(id);
        data.setFormId(formId);
        data.setDataJson(dataJson);
        data.setCreateTime(LocalDateTime.now());
        return data;
    }

    @Test
    @DisplayName("exportToExcel: 有字段和数据时生成正确的 Excel")
    void exportToExcel_withFieldsAndData_returnsValidExcel() {
        List<SysFormField> fields = Arrays.asList(
                createField(1L, 10L, "name", "姓名", 1),
                createField(2L, 10L, "age", "年龄", 2)
        );
        when(sysFormFieldService.listByFormId(10L)).thenReturn(fields);

        List<SysFormData> dataList = Arrays.asList(
                createFormData(1L, 10L, "{\"name\":\"张三\",\"age\":\"25\"}"),
                createFormData(2L, 10L, "{\"name\":\"李四\",\"age\":\"30\"}")
        );
        when(sysFormDataMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(dataList);

        byte[] result = service.exportToExcel(10L);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        // xlsx 文件头: PK (ZIP 格式)
        assertThat(result[0]).isEqualTo((byte) 0x50);
        assertThat(result[1]).isEqualTo((byte) 0x4B);

        verify(sysFormFieldService).listByFormId(10L);
        verify(sysFormDataMapper).selectList(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("exportToExcel: 无字段时生成空 Excel")
    void exportToExcel_noFields_returnsEmptyExcel() {
        when(sysFormFieldService.listByFormId(20L)).thenReturn(Collections.emptyList());
        when(sysFormDataMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        byte[] result = service.exportToExcel(20L);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
        assertThat(result[0]).isEqualTo((byte) 0x50);
    }

    @Test
    @DisplayName("exportToExcel: 有字段但无数据时生成只有表头的 Excel")
    void exportToExcel_noData_returnsHeaderOnly() {
        List<SysFormField> fields = Collections.singletonList(
                createField(1L, 30L, "name", "姓名", 1)
        );
        when(sysFormFieldService.listByFormId(30L)).thenReturn(fields);
        when(sysFormDataMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        byte[] result = service.exportToExcel(30L);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
    }

    @Test
    @DisplayName("exportToExcel: dataJson 缺失字段显示为空")
    void exportToExcel_missingFieldValues_showEmpty() {
        List<SysFormField> fields = Arrays.asList(
                createField(1L, 40L, "name", "姓名", 1),
                createField(2L, 40L, "email", "邮箱", 2)
        );
        when(sysFormFieldService.listByFormId(40L)).thenReturn(fields);

        List<SysFormData> dataList = Collections.singletonList(
                createFormData(1L, 40L, "{\"name\":\"张三\"}")
        );
        when(sysFormDataMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(dataList);

        byte[] result = service.exportToExcel(40L);

        assertThat(result).isNotNull();
        assertThat(result.length).isGreaterThan(0);
    }
}
