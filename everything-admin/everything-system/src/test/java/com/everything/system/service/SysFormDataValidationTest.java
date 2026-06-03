package com.everything.system.service;

import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.service.impl.SysFormDataServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DisplayName("SysFormDataService dataJson 校验")
class SysFormDataValidationTest {

    private SysFormDataServiceImpl formDataService;
    private SysFormFieldService formFieldService;
    private SysFormDataMapper formDataMapper;

    @BeforeEach
    void setUp() {
        formFieldService = mock(SysFormFieldService.class);
        formDataMapper = mock(SysFormDataMapper.class);
        formDataService = new SysFormDataServiceImpl(formFieldService);
        try {
            var mapperField = com.baomidou.mybatisplus.extension.service.impl.ServiceImpl.class.getDeclaredField("baseMapper");
            mapperField.setAccessible(true);
            mapperField.set(formDataService, formDataMapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private SysFormField createField(Long formId, String fieldName, String fieldType,
                                      Integer required, String validationRules) {
        SysFormField field = new SysFormField();
        field.setId(1L);
        field.setFormId(formId);
        field.setFieldName(fieldName);
        field.setFieldLabel(fieldName);
        field.setFieldType(fieldType);
        field.setRequired(required);
        field.setValidationRules(validationRules);
        return field;
    }

    // ===== required 字段校验 =====

    @Test
    @DisplayName("必填字段缺失时抛出 ServiceException")
    void validateDataJson_requiredFieldMissing_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "name", "input", 1, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("name");
    }

    @Test
    @DisplayName("必填字段为空字符串时抛出 ServiceException")
    void validateDataJson_requiredFieldEmpty_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "name", "input", 1, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"name\":\"\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("name");
    }

    @Test
    @DisplayName("必填字段有值时校验通过")
    void validateDataJson_requiredFieldPresent_passes() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "name", "input", 1, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"name\":\"张三\"}";

        // 不抛异常即通过
        formDataService.validateDataJson(formId, dataJson);
    }

    @Test
    @DisplayName("非必填字段可以为空")
    void validateDataJson_optionalFieldEmpty_passes() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "remark", "textarea", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"remark\":\"\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    // ===== 类型校验 =====

    @Test
    @DisplayName("number 类型字段值为非数字时抛出异常")
    void validateDataJson_numberTypeInvalid_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "age", "number", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"age\":\"abc\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("age");
    }

    @Test
    @DisplayName("number 类型字段值为有效数字时校验通过")
    void validateDataJson_numberTypeValid_passes() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "age", "number", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"age\":\"25\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    @Test
    @DisplayName("date 类型字段值为无效日期时抛出异常")
    void validateDataJson_dateTypeInvalid_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "birthday", "date", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"birthday\":\"not-a-date\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("birthday");
    }

    @Test
    @DisplayName("date 类型字段值为有效日期时校验通过")
    void validateDataJson_dateTypeValid_passes() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "birthday", "date", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"birthday\":\"2024-01-15\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    @Test
    @DisplayName("datetime 类型字段值为有效日期时间时校验通过")
    void validateDataJson_datetimeTypeValid_passes() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "startTime", "datetime", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"startTime\":\"2024-01-15 10:30:00\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    @Test
    @DisplayName("datetime 类型字段值为无效日期时间时抛出异常")
    void validateDataJson_datetimeTypeInvalid_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "startTime", "datetime", 0, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"startTime\":\"invalid-datetime\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("startTime");
    }

    // ===== validationRules 校验 =====

    @Test
    @DisplayName("minLength 规则：值长度不足时抛出异常")
    void validateDataJson_minLengthViolation_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "username", "input", 1, "{\"minLength\":3}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"username\":\"ab\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("username");
    }

    @Test
    @DisplayName("maxLength 规则：值超出最大长度时抛出异常")
    void validateDataJson_maxLengthViolation_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "username", "input", 0, "{\"maxLength\":5}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"username\":\"超长的用户名内容\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("username");
    }

    @Test
    @DisplayName("min 规则：数字小于最小值时抛出异常")
    void validateDataJson_minValueViolation_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "age", "number", 0, "{\"min\":18}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"age\":\"10\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("age");
    }

    @Test
    @DisplayName("max 规则：数字大于最大值时抛出异常")
    void validateDataJson_maxValueViolation_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "age", "number", 0, "{\"max\":100}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"age\":\"200\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("age");
    }

    @Test
    @DisplayName("pattern 规则：值不匹配正则时抛出异常")
    void validateDataJson_patternViolation_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "phone", "input", 0, "{\"pattern\":\"^1\\\\d{10}$\"}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"phone\":\"12345\"}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class)
            .hasMessageContaining("phone");
    }

    @Test
    @DisplayName("pattern 规则：值匹配正则时校验通过")
    void validateDataJson_patternMatch_passes() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "phone", "input", 0, "{\"pattern\":\"^1\\\\d{10}$\"}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"phone\":\"13800138000\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    // ===== 边界情况 =====

    @Test
    @DisplayName("多个字段中有多个错误时抛出异常")
    void validateDataJson_multipleErrors_throwsException() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "name", "input", 1, null),
            createField(formId, "age", "number", 1, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{}";

        assertThatThrownBy(() -> formDataService.validateDataJson(formId, dataJson))
            .isInstanceOf(ServiceException.class);
    }

    @Test
    @DisplayName("无字段定义时校验直接通过")
    void validateDataJson_noFields_passes() {
        Long formId = 1L;
        when(formFieldService.listByFormId(formId)).thenReturn(new ArrayList<>());

        String dataJson = "{\"anything\":\"value\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    @Test
    @DisplayName("select/radio/checkbox 类型不做数字或日期校验")
    void validateDataJson_selectType_passesWithoutTypeCheck() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "gender", "select", 1, null)
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"gender\":\"male\"}";

        formDataService.validateDataJson(formId, dataJson);
    }

    @Test
    @DisplayName("file 类型字段不做文本校验")
    void validateDataJson_fileType_passesWithoutTextCheck() {
        Long formId = 1L;
        List<SysFormField> fields = List.of(
            createField(formId, "attachment", "file", 0, "{\"maxSize\":5}")
        );
        when(formFieldService.listByFormId(formId)).thenReturn(fields);

        String dataJson = "{\"attachment\":\"uploads/file.pdf\"}";

        formDataService.validateDataJson(formId, dataJson);
    }
}
