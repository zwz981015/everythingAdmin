package com.everything.system.service.impl;

import com.everything.system.entity.GenTable;
import freemarker.template.Configuration;
import freemarker.template.Template;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.io.StringWriter;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * FreeMarker 模板引擎 - 处理代码生成模板
 */
@Component
@RequiredArgsConstructor
public class GenTemplateEngine {

    private final Configuration freemarkerConfiguration;

    /**
     * 处理模板并生成代码
     *
     * @param templateName 模板文件名（如 entity.ftl）
     * @param genTable     表配置数据
     * @return 生成的代码字符串
     */
    public String process(String templateName, GenTable genTable) throws Exception {
        Template template = freemarkerConfiguration.getTemplate(templateName);

        Map<String, Object> dataModel = new HashMap<>();
        dataModel.put("table", genTable);
        dataModel.put("className", genTable.getClassName());
        dataModel.put("packageName", genTable.getPackageName());
        dataModel.put("tableName", genTable.getTableName());
        dataModel.put("tableComment", genTable.getTableComment() != null ? genTable.getTableComment() : "");
        dataModel.put("moduleName", genTable.getModuleName());
        dataModel.put("businessName", genTable.getBusinessName());
        dataModel.put("functionName", genTable.getFunctionName() != null ? genTable.getFunctionName() : "");
        dataModel.put("functionAuthor", genTable.getFunctionAuthor() != null ? genTable.getFunctionAuthor() : "");
        dataModel.put("columns", genTable.getColumns() != null ? genTable.getColumns() : Collections.emptyList());
        dataModel.put("pkColumn", getPkColumn(genTable));
        dataModel.put("camelClassName", toCamelCase(genTable.getClassName()));

        StringWriter writer = new StringWriter();
        template.process(dataModel, writer);
        return writer.toString();
    }

    private Object getPkColumn(GenTable genTable) {
        if (genTable.getColumns() == null) return null;
        return genTable.getColumns().stream()
                .filter(c -> "1".equals(c.getIsPk()))
                .findFirst()
                .orElse(null);
    }

    private String toCamelCase(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
}
