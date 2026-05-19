package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.GenTable;
import com.everything.system.service.GenTableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 代码生成控制器
 */
@Tag(name = "代码生成")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/gen")
public class GenController {

    private final GenTableService genTableService;

    /**
     * 分页查询代码生成表列表
     */
    @Operation(summary = "分页查询代码生成表列表")
    @GetMapping("/page")
    public Result<Page<GenTable>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<GenTable> page = genTableService.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 查询数据库表列表
     */
    @Operation(summary = "查询数据库表列表")
    @GetMapping("/db/list")
    public Result<List<GenTable>> listDbTables(@RequestParam Map<String, Object> query) {
        List<GenTable> tables = genTableService.selectDbTableList(query);
        return Result.success(tables);
    }

    /**
     * 根据表名查询表信息
     */
    @Operation(summary = "根据表名查询表信息")
    @GetMapping("/db/{tableName}")
    public Result<GenTable> getDbTable(@PathVariable String tableName) {
        GenTable table = genTableService.selectDbTableByName(tableName);
        return Result.success(table);
    }

    /**
     * 导入表结构
     */
    @Operation(summary = "导入表结构")
    @OperLog("导入表结构")
    @PostMapping("/import")
    public Result<Void> importTables(@RequestBody List<GenTable> tableList) {
        genTableService.importGenTable(tableList);
        return Result.success();
    }

    /**
     * 根据ID查询表信息
     */
    @Operation(summary = "根据ID查询表信息")
    @GetMapping("/{tableId}")
    public Result<GenTable> getById(@PathVariable Long tableId) {
        GenTable table = genTableService.getById(tableId);
        return Result.success(table);
    }

    /**
     * 更新表信息
     */
    @Operation(summary = "更新代码生成配置")
    @OperLog("更新代码生成配置")
    @PutMapping
    public Result<Void> update(@RequestBody GenTable genTable) {
        genTableService.updateGenTable(genTable);
        return Result.success();
    }

    /**
     * 删除表信息
     */
    @Operation(summary = "删除代码生成配置")
    @OperLog("删除代码生成配置")
    @DeleteMapping("/{tableIds}")
    public Result<Void> delete(@PathVariable List<Long> tableIds) {
        genTableService.deleteGenTableByIds(tableIds);
        return Result.success();
    }

    /**
     * 预览代码
     */
    @Operation(summary = "预览代码")
    @GetMapping("/preview/{tableId}")
    public Result<Map<String, String>> previewCode(@PathVariable Long tableId) {
        Map<String, String> codeMap = genTableService.previewCode(tableId);
        return Result.success(codeMap);
    }

    /**
     * 生成代码（下载zip）
     */
    @Operation(summary = "生成代码（下载zip）")
    @OperLog("生成代码")
    @GetMapping(value = "/download/{tableNames}", produces = "application/zip")
    public void downloadCode(@PathVariable String tableNames, HttpServletResponse response) throws IOException {
        byte[] data = genTableService.downloadCode(tableNames);
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=" + tableNames + ".zip");
        response.getOutputStream().write(data);
        response.getOutputStream().flush();
    }

    /**
     * 同步数据库表结构
     */
    @Operation(summary = "同步数据库表结构")
    @OperLog("同步表结构")
    @GetMapping("/synchDb/{tableName}")
    public Result<Void> synchDb(@PathVariable String tableName) {
        genTableService.synchDb(tableName);
        return Result.success();
    }
}
