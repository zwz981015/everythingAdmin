package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.common.security.LoginUser;
import com.everything.common.security.SecurityUtils;
import com.everything.system.aspect.OperLog;
import com.everything.system.dto.PublishFormMenuDTO;
import com.everything.system.entity.Menu;
import com.everything.system.service.MenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜单控制器
 */
@Tag(name = "菜单管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/menu")
public class MenuController {

    private final MenuService menuService;

    /**
     * 获取菜单树（所有菜单，用于管理）
     */
    @Operation(summary = "获取菜单树")
    @GetMapping("/tree")
    public Result<List<Map<String, Object>>> tree() {
        List<Map<String, Object>> tree = menuService.treeList();
        return Result.success(tree);
    }

    /**
     * 获取当前用户的菜单树
     */
    @Operation(summary = "获取当前用户的菜单树")
    @GetMapping("/user")
    public Result<List<Map<String, Object>>> userMenus() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            return Result.success(List.of());
        }
        List<Map<String, Object>> tree = menuService.getUserMenus(loginUser.getRoleIds());
        return Result.success(tree);
    }

    /**
     * 根据ID查询菜单
     */
    @Operation(summary = "根据ID查询菜单")
    @GetMapping("/{id}")
    public Result<Menu> getById(@PathVariable Long id) {
        Menu menu = menuService.getById(id);
        return Result.success(menu);
    }

    /**
     * 创建菜单
     */
    @Operation(summary = "创建菜单")
    @OperLog("创建菜单")
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping
    public Result<Void> create(@RequestBody Menu menu) {
        menuService.create(menu);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    /**
     * 更新菜单
     */
    @Operation(summary = "更新菜单")
    @OperLog("更新菜单")
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @PutMapping
    public Result<Void> update(@RequestBody Menu menu) {
        menuService.update(menu);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    /**
     * 删除菜单
     */
    @Operation(summary = "删除菜单")
    @OperLog("删除菜单")
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    /**
     * 根据角色ID获取菜单ID列表
     */
    @Operation(summary = "根据角色ID获取菜单ID列表")
    @GetMapping("/role/{roleId}")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = menuService.getMenuIdsByRoleId(roleId);
        return Result.success(menuIds);
    }

    /**
     * 发布表单为菜单
     */
    @Operation(summary = "发布表单为菜单")
    @OperLog("发布表单为菜单")
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping("/publish-form")
    public Result<Void> publishFormAsMenu(@RequestBody PublishFormMenuDTO dto) {
        menuService.publishFormAsMenu(dto.parentId(), dto.formKey(), dto.formName(), dto.icon(), dto.sort(), dto.menuMode());
        Result<Void> result = Result.success();
        result.setMessage("发布成功");
        return result;
    }
}
