package com.everything.system.controller;

import com.everything.system.model.excel.DeptExcelModel;
import com.everything.system.model.excel.RoleExcelModel;
import com.everything.system.model.excel.SysConfigExcelModel;
import com.everything.system.model.excel.UserExcelModel;
import com.everything.system.service.DeptService;
import com.everything.system.service.ExportService;
import com.everything.system.service.RoleService;
import com.everything.system.service.SysConfigService;
import com.everything.system.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 通用导出控制器
 */
@Tag(name = "通用导出")
@RequiredArgsConstructor
@RestController
@RequestMapping("/export")
public class ExportController {

    private final ExportService exportService;
    private final UserService userService;
    private final RoleService roleService;
    private final DeptService deptService;
    private final SysConfigService sysConfigService;

    /**
     * 导出用户列表
     */
    @Operation(summary = "导出用户列表")
    @PostMapping("/users")
    public ResponseEntity<byte[]> exportUsers() {
        List<UserExcelModel> data = userService.exportUsers();
        byte[] bytes = exportService.exportToExcel(data, UserExcelModel.class, "用户列表");
        return buildResponse(bytes, "用户列表");
    }

    /**
     * 导出角色列表
     */
    @Operation(summary = "导出角色列表")
    @PostMapping("/roles")
    public ResponseEntity<byte[]> exportRoles() {
        List<RoleExcelModel> data = roleService.exportRoles();
        byte[] bytes = exportService.exportToExcel(data, RoleExcelModel.class, "角色列表");
        return buildResponse(bytes, "角色列表");
    }

    /**
     * 导出部门列表
     */
    @Operation(summary = "导出部门列表")
    @PostMapping("/depts")
    public ResponseEntity<byte[]> exportDepts() {
        List<DeptExcelModel> data = deptService.exportDepts();
        byte[] bytes = exportService.exportToExcel(data, DeptExcelModel.class, "部门列表");
        return buildResponse(bytes, "部门列表");
    }

    /**
     * 导出系统配置
     */
    @Operation(summary = "导出系统配置")
    @PostMapping("/configs")
    public ResponseEntity<byte[]> exportConfigs() {
        List<SysConfigExcelModel> data = sysConfigService.exportConfigs();
        byte[] bytes = exportService.exportToExcel(data, SysConfigExcelModel.class, "系统配置");
        return buildResponse(bytes, "系统配置");
    }

    private ResponseEntity<byte[]> buildResponse(byte[] bytes, String name) {
        String filename = URLEncoder.encode(name + "_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(bytes);
    }
}
