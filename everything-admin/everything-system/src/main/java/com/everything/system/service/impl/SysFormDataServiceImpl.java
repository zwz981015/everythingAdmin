package com.everything.system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysFormData;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.service.SysFormDataService;
import com.everything.system.service.SysFormFieldService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysFormDataServiceImpl extends ServiceImpl<SysFormDataMapper, SysFormData> implements SysFormDataService {

    private final SysFormFieldService sysFormFieldService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Page<SysFormData> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<SysFormData> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysFormData> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
            Long formId = query.get("formId") != null ? Long.parseLong(query.get("formId").toString()) : null;
            if (formId != null) {
                wrapper.eq(SysFormData::getFormId, formId);
            }

            String keyword = query.get("keyword") != null ? query.get("keyword").toString().trim() : null;
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like(SysFormData::getDataJson, keyword);
            }
        }

        String orderBy = query != null && query.get("orderBy") != null ? query.get("orderBy").toString() : null;
        String orderDir = query != null && query.get("orderDir") != null ? query.get("orderDir").toString() : "asc";
        if (orderBy != null && !orderBy.isEmpty()) {
            boolean isAsc = !"desc".equalsIgnoreCase(orderDir);
            switch (orderBy) {
                case "createTime" -> wrapper.orderBy(true, isAsc, SysFormData::getCreateTime);
                case "updateTime" -> wrapper.orderBy(true, isAsc, SysFormData::getUpdateTime);
                case "id" -> wrapper.orderBy(true, isAsc, SysFormData::getId);
                default -> wrapper.orderByDesc(SysFormData::getCreateTime);
            }
        } else {
            wrapper.orderByDesc(SysFormData::getCreateTime);
        }

        return this.page(page, wrapper);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的数据");
        }
        this.removeByIds(ids);
    }

    @Override
    public void validateDataJson(Long formId, String dataJson) {
        List<SysFormField> fields = sysFormFieldService.listByFormId(formId);
        if (fields == null || fields.isEmpty()) {
            return;
        }

        JsonNode dataNode;
        try {
            dataNode = objectMapper.readTree(dataJson);
        } catch (Exception e) {
            throw new ServiceException(400, "表单数据格式错误");
        }

        for (SysFormField field : fields) {
            String fieldName = field.getFieldName();
            JsonNode valueNode = dataNode.get(fieldName);

            // 必填校验
            if (field.getRequired() != null && field.getRequired() == 1) {
                if (valueNode == null || valueNode.isNull()
                        || (valueNode.isTextual() && valueNode.asText().isBlank())) {
                    throw new ServiceException(400, "必填字段不能为空: " + fieldName);
                }
            }

            // 值不存在或为空时跳过后续校验
            if (valueNode == null || valueNode.isNull()
                    || (valueNode.isTextual() && valueNode.asText().isBlank())) {
                continue;
            }

            String strValue = valueNode.asText();

            // 类型校验
            String fieldType = field.getFieldType();
            if ("number".equals(fieldType)) {
                try {
                    Double.parseDouble(strValue);
                } catch (NumberFormatException e) {
                    throw new ServiceException(400, "字段格式不正确(需要数字): " + fieldName);
                }
            } else if ("date".equals(fieldType)) {
                if (!Pattern.matches("^\\d{4}-\\d{2}-\\d{2}$", strValue)) {
                    throw new ServiceException(400, "日期格式不正确(需要YYYY-MM-DD): " + fieldName);
                }
            } else if ("datetime".equals(fieldType)) {
                if (!Pattern.matches("^\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}:\\d{2}", strValue)) {
                    throw new ServiceException(400, "日期时间格式不正确: " + fieldName);
                }
            }

            // validationRules 校验
            if (field.getValidationRules() != null && !field.getValidationRules().isBlank()) {
                JsonNode rules;
                try {
                    rules = objectMapper.readTree(field.getValidationRules());
                } catch (Exception e) {
                    log.warn("字段 {} 的 validationRules 解析失败: {}", fieldName, e.getMessage());
                    continue;
                }

                if (rules.has("minLength")) {
                    int minLen = rules.get("minLength").asInt();
                    if (strValue.length() < minLen) {
                        throw new ServiceException(400,
                                "字段长度不能少于" + minLen + "个字符: " + fieldName);
                    }
                }
                if (rules.has("maxLength")) {
                    int maxLen = rules.get("maxLength").asInt();
                    if (strValue.length() > maxLen) {
                        throw new ServiceException(400,
                                "字段长度不能超过" + maxLen + "个字符: " + fieldName);
                    }
                }
                if (rules.has("min")) {
                    double minVal = rules.get("min").asDouble();
                    double numVal = Double.parseDouble(strValue);
                    if (numVal < minVal) {
                        throw new ServiceException(400,
                                "字段值不能小于" + minVal + ": " + fieldName);
                    }
                }
                if (rules.has("max")) {
                    double maxVal = rules.get("max").asDouble();
                    double numVal = Double.parseDouble(strValue);
                    if (numVal > maxVal) {
                        throw new ServiceException(400,
                                "字段值不能大于" + maxVal + ": " + fieldName);
                    }
                }
                if (rules.has("pattern")) {
                    String regex = rules.get("pattern").asText();
                    if (!Pattern.matches(regex, strValue)) {
                        throw new ServiceException(400,
                                "字段格式不正确: " + fieldName);
                    }
                }
            }
        }
    }

    @Override
    public byte[] exportToExcel(Long formId) {
        // 1. 获取字段定义 → 生成动态表头
        List<SysFormField> fields = sysFormFieldService.listByFormId(formId);
        List<List<String>> heads = new ArrayList<>();
        for (SysFormField field : fields) {
            List<String> head = new ArrayList<>();
            head.add(field.getFieldLabel());
            heads.add(head);
        }

        // 2. 查询数据
        LambdaQueryWrapper<SysFormData> wrapper = new LambdaQueryWrapper<>();
        if (formId != null) {
            wrapper.eq(SysFormData::getFormId, formId);
        }
        wrapper.orderByDesc(SysFormData::getCreateTime);
        List<SysFormData> dataList = this.list(wrapper);

        // 3. 解析 dataJson → 生成数据行
        List<List<Object>> rows = new ArrayList<>();
        for (SysFormData formData : dataList) {
            List<Object> row = new ArrayList<>();
            JsonNode dataNode;
            try {
                dataNode = objectMapper.readTree(formData.getDataJson());
            } catch (Exception e) {
                // dataJson 解析失败，每列填空
                for (int i = 0; i < fields.size(); i++) {
                    row.add("");
                }
                rows.add(row);
                continue;
            }
            for (SysFormField field : fields) {
                JsonNode valueNode = dataNode.get(field.getFieldName());
                if (valueNode == null || valueNode.isNull()) {
                    row.add("");
                } else {
                    row.add(valueNode.asText());
                }
            }
            rows.add(row);
        }

        // 4. EasyExcel 动态表头写入
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        if (heads.isEmpty()) {
            // 无字段定义，生成空 sheet
            EasyExcel.write(outputStream).sheet("表单数据").doWrite(rows);
        } else {
            EasyExcel.write(outputStream)
                    .head(heads)
                    .sheet("表单数据")
                    .doWrite(rows);
        }
        return outputStream.toByteArray();
    }
}
