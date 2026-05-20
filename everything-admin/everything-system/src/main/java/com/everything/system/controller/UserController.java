package com.everything.system.controller;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.ExcelResultVO;
import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.User;
import com.everything.system.model.excel.UserExcelModel;
import com.everything.system.service.UserService;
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
 * 用户控制器
 */
@Tag(name = "用户管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/user")
public class UserController {

    private final UserService userService;

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户列表")
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/page")
    public Result<Page<User>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<User> page = userService.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据ID查询用户
     */
    @Operation(summary = "根据ID查询用户")
    @PreAuthorize("hasAuthority('system:user:query')")
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        // 不返回密码
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 创建用户
     */
    @Operation(summary = "创建用户")
    @OperLog("创建用户")
    @PreAuthorize("hasAuthority('system:user:add')")
    @PostMapping
    public Result<Void> create(@RequestBody User user) {
        userService.create(user);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    /**
     * 更新用户
     */
    @Operation(summary = "更新用户")
    @OperLog("更新用户")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping
    public Result<Void> update(@RequestBody User user) {
        userService.update(user);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    /**
     * 删除用户
     */
    @Operation(summary = "删除用户")
    @OperLog("删除用户")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    /**
     * 分配角色
     */
    @Operation(summary = "分配角色")
    @OperLog("分配角色")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/{id}/roles")
    public Result<Void> assignRoles(@PathVariable Long id, @RequestBody List<Long> roleIds) {
        userService.assignRoles(id, roleIds);
        Result<Void> result = Result.success();
        result.setMessage("角色分配成功");
        return result;
    }

    /**
     * 获取用户角色ID列表
     */
    @Operation(summary = "获取用户角色ID列表")
    @PreAuthorize("hasAuthority('system:user:query')")
    @GetMapping("/{id}/roles")
    public Result<List<Long>> getRoleIds(@PathVariable Long id) {
        List<Long> roleIds = userService.getRoleIds(id);
        return Result.success(roleIds);
    }

    /**
     * 重置密码
     */
    @Operation(summary = "重置密码")
    @OperLog("重置密码")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/{id}/password")
    public Result<String> resetPassword(@PathVariable Long id) {
        String newPassword = userService.resetPassword(id);
        Result<String> result = new Result<>(200, "密码重置成功，新密码已生成", newPassword);
        return result;
    }

    /**
     * 切换用户状态
     */
    @Operation(summary = "切换用户状态")
    @OperLog("切换用户状态")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        userService.toggleStatus(id, body.get("status"));
        Result<Void> result = Result.success();
        result.setMessage("状态切换成功");
        return result;
    }

    /**
     * 批量删除用户
     */
    @Operation(summary = "批量删除用户")
    @OperLog("批量删除用户")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        userService.batchDelete(ids);
        Result<Void> result = Result.success();
        result.setMessage("批量删除成功");
        return result;
    }

    /**
     * 导出用户列表
     */
    @Operation(summary = "导出用户列表")
    @OperLog("导出用户")
    @PreAuthorize("hasAuthority('system:user:export')")
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportUsers() throws IOException {
        List<UserExcelModel> users = userService.exportUsers();

        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();
        EasyExcel.write(outputStream)
                .head(UserExcelModel.class)
                .sheet("用户列表")
                .doWrite(users);

        String filename = URLEncoder.encode("用户列表_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(outputStream.toByteArray());
    }

    /**
     * 导入用户列表
     */
    @Operation(summary = "导入用户列表")
    @OperLog("导入用户")
    @PreAuthorize("hasAuthority('system:user:import')")
    @PostMapping("/import")
    public Result<com.everything.common.result.ExcelResultVO> importUsers(@RequestParam("file") MultipartFile file) throws IOException {
        ExcelResultVO result = userService.importUsers(file.getInputStream());
        return Result.success(result);
    }
}
