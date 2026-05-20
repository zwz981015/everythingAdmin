package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.Role;
import com.everything.system.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色控制器
 */
@Tag(name = "角色管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/role")
public class RoleController {

    private final RoleService roleService;

    /**
     * 分页查询角色列表
     */
    @Operation(summary = "分页查询角色列表")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/page")
    public Result<Page<Role>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Role> page = roleService.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据ID查询角色
     */
    @Operation(summary = "根据ID查询角色")
    @GetMapping("/{id}")
    public Result<Role> getById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        return Result.success(role);
    }

    /**
     * 创建角色
     */
    @Operation(summary = "创建角色")
    @OperLog("创建角色")
    @PreAuthorize("hasAuthority('system:role:add')")
    @PostMapping
    public Result<Void> create(@RequestBody Role role) {
        roleService.create(role);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    /**
     * 更新角色
     */
    @Operation(summary = "更新角色")
    @OperLog("更新角色")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping
    public Result<Void> update(@RequestBody Role role) {
        roleService.update(role);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    /**
     * 删除角色
     */
    @Operation(summary = "删除角色")
    @OperLog("删除角色")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    /**
     * 获取角色菜单ID列表
     */
    @Operation(summary = "获取角色菜单ID列表")
    @GetMapping("/{id}/menus")
    public Result<List<Long>> getMenuIds(@PathVariable Long id) {
        List<Long> menuIds = roleService.getMenuIds(id);
        return Result.success(menuIds);
    }

    /**
     * 分配菜单权限
     */
    @Operation(summary = "分配菜单权限")
    @OperLog("分配菜单权限")
    @PutMapping("/{id}/menus")
    public Result<Void> assignMenus(@PathVariable Long id, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(id, menuIds);
        Result<Void> result = Result.success();
        result.setMessage("权限分配成功");
        return result;
    }

    /**
     * 切换角色状态
     */
    @Operation(summary = "切换角色状态")
    @OperLog("切换角色状态")
    @PutMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        roleService.toggleStatus(id, body.get("status"));
        Result<Void> result = Result.success();
        result.setMessage("状态切换成功");
        return result;
    }

    /**
     * 批量删除角色
     */
    @Operation(summary = "批量删除角色")
    @OperLog("批量删除角色")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        roleService.batchDelete(ids);
        Result<Void> result = Result.success();
        result.setMessage("批量删除成功");
        return result;
    }
}
