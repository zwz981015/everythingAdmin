package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.ExcelResultVO;
import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.Dept;
import com.everything.system.model.excel.DeptExcelModel;
import com.everything.system.service.DeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 部门控制器
 */
@Tag(name = "部门管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/dept")
public class DeptController {

    private final DeptService deptService;

    /**
     * 获取部门树形列表
     */
    @Operation(summary = "获取部门树形列表")
    @GetMapping("/tree")
    public Result<List<Dept>> tree() {
        List<Dept> tree = deptService.treeList();
        return Result.success(tree);
    }

    /**
     * 分页查询部门列表
     */
    @Operation(summary = "分页查询部门列表")
    @GetMapping("/page")
    public Result<Page<Dept>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Dept> page = deptService.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据ID查询部门
     */
    @Operation(summary = "根据ID查询部门")
    @GetMapping("/{id}")
    public Result<Dept> getById(@PathVariable Long id) {
        Dept dept = deptService.getById(id);
        return Result.success(dept);
    }

    /**
     * 新增部门
     */
    @OperLog("新增部门")
    @Operation(summary = "新增部门")
    @PreAuthorize("hasAuthority('system:dept:add')")
    @PostMapping
    public Result<Void> add(@RequestBody Dept dept) {
        deptService.add(dept);
        return Result.success();
    }

    /**
     * 更新部门
     */
    @OperLog("更新部门")
    @Operation(summary = "更新部门")
    @PreAuthorize("hasAuthority('system:dept:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Dept dept) {
        dept.setId(id);
        deptService.update(dept);
        return Result.success();
    }

    /**
     * 删除部门
     */
    @OperLog("删除部门")
    @Operation(summary = "删除部门")
    @PreAuthorize("hasAuthority('system:dept:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        deptService.delete(id);
        return Result.success();
    }

    /**
     * 导出部门列表
     */
    @OperLog("导出部门")
    @Operation(summary = "导出部门列表")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportDepts() throws IOException {
        List<DeptExcelModel> depts = deptService.exportDepts();

        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        com.alibaba.excel.EasyExcel.write(outputStream)
                .head(DeptExcelModel.class)
                .sheet("部门列表")
                .doWrite(depts);

        String filename = URLEncoder.encode("部门列表_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(outputStream.toByteArray());
    }

    /**
     * 导入部门列表
     */
    @OperLog("导入部门")
    @Operation(summary = "导入部门列表")
    @PostMapping("/import")
    public Result<ExcelResultVO> importDepts(@RequestParam("file") MultipartFile file) throws IOException {
        ExcelResultVO result = deptService.importDepts(file.getInputStream());
        return Result.success(result);
    }
}
