package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.GenTable;
import com.everything.system.entity.GenTableColumn;
import com.everything.system.mapper.GenTableColumnMapper;
import com.everything.system.mapper.GenTableMapper;
import com.everything.system.service.GenTableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class GenTableServiceImpl implements GenTableService {

    private final GenTableMapper genTableMapper;
    private final GenTableColumnMapper genTableColumnMapper;
    private final GenTemplateEngine templateEngine;

    private static final Map<String, String> TEMPLATE_MAP = Map.ofEntries(
            Map.entry("Entity.java", "gen/entity.ftl"),
            Map.entry("Mapper.java", "gen/mapper.ftl"),
            Map.entry("Service.java", "gen/service.ftl"),
            Map.entry("ServiceImpl.java", "gen/serviceImpl.ftl"),
            Map.entry("Controller.java", "gen/controller.ftl"),
            Map.entry("index.vue", "gen/vue.ftl"),
            Map.entry("api.ts", "gen/api.ftl"),
            Map.entry("menu.sql", "gen/sql.ftl")
    );

    @Override
    public Page<GenTable> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<GenTable> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<GenTable> wrapper = new LambdaQueryWrapper<>();
        if (query != null) {
            String tableName = (String) query.get("tableName");
            String tableComment = (String) query.get("tableComment");
            if (tableName != null && !tableName.isBlank()) wrapper.like(GenTable::getTableName, tableName);
            if (tableComment != null && !tableComment.isBlank()) wrapper.like(GenTable::getTableComment, tableComment);
        }
        wrapper.orderByDesc(GenTable::getCreateTime);
        return genTableMapper.selectPage(page, wrapper);
    }

    @Override
    public GenTable getById(Long tableId) {
        GenTable genTable = genTableMapper.selectById(tableId);
        if (genTable == null) throw new ServiceException("表信息不存在");
        List<GenTableColumn> columns = genTableColumnMapper.selectList(
                new LambdaQueryWrapper<GenTableColumn>()
                        .eq(GenTableColumn::getTableId, tableId)
                        .orderByAsc(GenTableColumn::getSort));
        genTable.setColumns(columns);
        return genTable;
    }

    @Override
    public List<GenTable> selectDbTableList(Map<String, Object> query) {
        return genTableMapper.selectDbTableList(query);
    }

    @Override
    public GenTable selectDbTableByName(String tableName) {
        Map<String, Object> query = new HashMap<>();
        query.put("tableName", tableName);
        List<GenTable> tables = genTableMapper.selectDbTableList(query);
        return tables.isEmpty() ? null : tables.get(0);
    }

    @Override
    @Transactional
    public void importGenTable(List<GenTable> tableList) {
        for (GenTable table : tableList) {
            GenTable existTable = genTableMapper.selectOne(
                    new LambdaQueryWrapper<GenTable>().eq(GenTable::getTableName, table.getTableName()));
            if (existTable != null) throw new ServiceException("表[" + table.getTableName() + "]已存在");
            if (table.getFunctionAuthor() == null || table.getFunctionAuthor().isBlank()) table.setFunctionAuthor("admin");
            if (table.getPackageName() == null || table.getPackageName().isBlank()) table.setPackageName("com.everything.system");
            if (table.getModuleName() == null || table.getModuleName().isBlank()) table.setModuleName("system");
            genTableMapper.insert(table);
            if (table.getColumns() != null) {
                for (GenTableColumn column : table.getColumns()) {
                    column.setTableId(table.getTableId());
                    genTableColumnMapper.insert(column);
                }
            }
        }
    }

    @Override
    @Transactional
    public void updateGenTable(GenTable genTable) {
        GenTable existTable = genTableMapper.selectById(genTable.getTableId());
        if (existTable == null) throw new ServiceException("表信息不存在");
        genTableMapper.updateById(genTable);
        if (genTable.getColumns() != null) {
            // 物理删除旧列（绕过软删除）
            genTableColumnMapper.delete(new LambdaQueryWrapper<GenTableColumn>()
                    .eq(GenTableColumn::getTableId, genTable.getTableId()));
            for (GenTableColumn column : genTable.getColumns()) {
                column.setColumnId(null);
                column.setTableId(genTable.getTableId());
                genTableColumnMapper.insert(column);
            }
        }
    }

    @Override
    @Transactional
    public void deleteGenTableByIds(List<Long> tableIds) {
        if (tableIds == null || tableIds.isEmpty()) throw new ServiceException("请选择要删除的表");
        genTableMapper.deleteBatchIds(tableIds);
        genTableColumnMapper.delete(new LambdaQueryWrapper<GenTableColumn>().in(GenTableColumn::getTableId, tableIds));
    }

    @Override
    public Map<String, String> previewCode(Long tableId) {
        GenTable genTable = getById(tableId);
        Map<String, String> codeMap = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : TEMPLATE_MAP.entrySet()) {
            try {
                codeMap.put(entry.getKey(), templateEngine.process(entry.getValue(), genTable));
            } catch (Exception e) {
                log.error("生成{}失败: {}", entry.getKey(), e.getMessage(), e);
                codeMap.put(entry.getKey(), "// 生成失败: " + e.getMessage());
            }
        }
        return codeMap;
    }

    @Override
    public byte[] downloadCode(String tableNames) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (String name : tableNames.split(",")) {
                GenTable table = genTableMapper.selectOne(
                        new LambdaQueryWrapper<GenTable>().eq(GenTable::getTableName, name.trim()));
                if (table == null) throw new ServiceException("表[" + name + "]不存在");
                table.setColumns(genTableColumnMapper.selectList(
                        new LambdaQueryWrapper<GenTableColumn>()
                                .eq(GenTableColumn::getTableId, table.getTableId())
                                .orderByAsc(GenTableColumn::getSort)));
                String pkgPath = table.getPackageName().replace(".", "/");
                String className = table.getClassName();
                String camelName = toCamelCase(className);
                addToZip(zos, pkgPath + "/entity/" + className + ".java", templateEngine.process("gen/entity.ftl", table));
                addToZip(zos, pkgPath + "/mapper/" + className + "Mapper.java", templateEngine.process("gen/mapper.ftl", table));
                addToZip(zos, pkgPath + "/service/" + className + "Service.java", templateEngine.process("gen/service.ftl", table));
                addToZip(zos, pkgPath + "/service/impl/" + className + "ServiceImpl.java", templateEngine.process("gen/serviceImpl.ftl", table));
                addToZip(zos, pkgPath + "/controller/" + className + "Controller.java", templateEngine.process("gen/controller.ftl", table));
                addToZip(zos, "vue/" + camelName + "/index.vue", templateEngine.process("gen/vue.ftl", table));
                addToZip(zos, "api/" + camelName + ".ts", templateEngine.process("gen/api.ftl", table));
                addToZip(zos, "sql/" + camelName + ".sql", templateEngine.process("gen/sql.ftl", table));
            }
            zos.finish();
            return baos.toByteArray();
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("生成代码失败: " + e.getMessage());
        }
    }

    private void addToZip(ZipOutputStream zos, String entryName, String content) throws Exception {
        zos.putNextEntry(new ZipEntry(entryName));
        zos.write(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        zos.closeEntry();
    }

    @Override
    @Transactional
    public void synchDb(String tableName) {
        GenTable genTable = genTableMapper.selectOne(
                new LambdaQueryWrapper<GenTable>().eq(GenTable::getTableName, tableName));
        if (genTable == null) throw new ServiceException("表[" + tableName + "]不存在");
        List<GenTableColumn> dbColumns = genTableMapper.selectDbColumns(tableName);
        genTableColumnMapper.delete(new LambdaQueryWrapper<GenTableColumn>().eq(GenTableColumn::getTableId, genTable.getTableId()));
        for (GenTableColumn column : dbColumns) {
            column.setTableId(genTable.getTableId());
            if (column.getJavaType() == null || column.getJavaType().isBlank()) column.setJavaType(toJavaType(column.getColumnType()));
            if (column.getJavaField() == null || column.getJavaField().isBlank()) column.setJavaField(toCamelCaseField(column.getColumnName()));
            column.setIsPk("PRI".equals(column.getColumnKey()) ? "1" : "0");
            column.setIsIncrement("auto_increment".equals(column.getExtra()) ? "1" : "0");
            genTableColumnMapper.insert(column);
        }
    }

    private String toJavaType(String columnType) {
        if (columnType == null) return "String";
        String type = columnType.toLowerCase();
        if (type.contains("bigint")) return "Long";
        if (type.contains("int")) return "Long";
        if (type.contains("decimal") || type.contains("numeric")) return "BigDecimal";
        if (type.contains("float")) return "Float";
        if (type.contains("double")) return "Double";
        if (type.contains("datetime") || type.contains("timestamp")) return "Date";
        if (type.contains("date")) return "Date";
        if (type.contains("time")) return "Date";
        if (type.contains("boolean") || type.contains("bit")) return "Boolean";
        return "String";
    }

    private String toCamelCaseField(String columnName) {
        if (columnName == null || columnName.isEmpty()) return columnName;
        StringBuilder sb = new StringBuilder();
        boolean nextUpper = false;
        for (char c : columnName.toCharArray()) {
            if (c == '_') { nextUpper = true; }
            else { sb.append(nextUpper ? Character.toUpperCase(c) : c); nextUpper = false; }
        }
        return sb.toString();
    }

    private String toCamelCase(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toLowerCase() + str.substring(1);
    }
}
