package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.system.entity.Menu;
import com.everything.system.entity.RoleMenu;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.RoleMenuMapper;
import com.everything.system.service.PermissionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final MenuMapper menuMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public Set<String> getUserButtonPermissions(Long userId, Set<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptySet();
        }

        // 查询用户所有角色关联的菜单ID
        List<RoleMenu> roleMenus = roleMenuMapper.selectList(
                new LambdaQueryWrapper<RoleMenu>()
                        .in(RoleMenu::getRoleId, roleIds)
        );

        if (roleMenus.isEmpty()) {
            return Collections.emptySet();
        }

        // 获取菜单ID列表
        List<Long> menuIds = roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        // 查询这些菜单（只查按钮类型 F）
        List<Menu> buttons = menuMapper.selectList(
                new LambdaQueryWrapper<Menu>()
                        .in(Menu::getId, menuIds)
                        .eq(Menu::getType, "F")
                        .eq(Menu::getDeleted, 0)
        );

        // 提取权限码
        return buttons.stream()
                .map(Menu::getCode)
                .filter(code -> code != null && !code.isBlank())
                .collect(Collectors.toSet());
    }
}
