package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Menu;
import com.everything.system.entity.RoleMenu;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.RoleMenuMapper;
import com.everything.system.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜单服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuMapper menuMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public List<Map<String, Object>> treeList() {
        List<Menu> menus = menuMapper.selectList(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getDeleted, 0)
                .orderByAsc(Menu::getSort));

        return buildTree(menus);
    }

    @Override
    public Menu getById(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new ServiceException("菜单不存在");
        }
        return menu;
    }

    @Override
    @Transactional
    public void create(Menu menu) {
        // 检查权限标识唯一性
        if (menu.getCode() != null && !menu.getCode().isBlank()) {
            Menu exist = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                    .eq(Menu::getCode, menu.getCode())
                    .eq(Menu::getDeleted, 0));
            if (exist != null) {
                throw new ServiceException("权限标识已存在");
            }
        }

        menuMapper.insert(menu);
    }

    @Override
    @Transactional
    public void update(Menu menu) {
        Menu exist = menuMapper.selectById(menu.getId());
        if (exist == null) {
            throw new ServiceException("菜单不存在");
        }

        // 检查权限标识唯一性
        if (menu.getCode() != null && !menu.getCode().isBlank()) {
            Menu duplicate = menuMapper.selectOne(new LambdaQueryWrapper<Menu>()
                    .eq(Menu::getCode, menu.getCode())
                    .eq(Menu::getDeleted, 0)
                    .ne(Menu::getId, menu.getId()));
            if (duplicate != null) {
                throw new ServiceException("权限标识已存在");
            }
        }

        menuMapper.updateById(menu);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new ServiceException("菜单不存在");
        }

        // 检查是否有子菜单
        List<Menu> children = menuMapper.selectList(new LambdaQueryWrapper<Menu>()
                .eq(Menu::getParentId, id)
                .eq(Menu::getDeleted, 0));
        if (!children.isEmpty()) {
            throw new ServiceException("请先删除子菜单");
        }

        // 删除角色菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>()
                .eq(RoleMenu::getMenuId, id));

        menuMapper.deleteById(id);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        List<RoleMenu> roleMenus = roleMenuMapper.selectList(new LambdaQueryWrapper<RoleMenu>()
                .eq(RoleMenu::getRoleId, roleId));
        return roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getUserMenus(Set<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return List.of();
        }
        List<Menu> userMenus = menuMapper.selectMenusByRoleIds(roleIds);
        if (userMenus.isEmpty()) {
            return List.of();
        }
        // 过滤：只保留有实际component的菜单
        List<Menu> pageMenus = userMenus.stream()
                .filter(m -> m.getComponent() != null && !m.getComponent().isBlank())
                .collect(Collectors.toList());
        if (pageMenus.isEmpty()) {
            return List.of();
        }
        // 包含有权限页面及其所有祖先目录
        Set<Long> ancestorIds = new HashSet<>();
        for (Menu menu : pageMenus) {
            collectAncestorIds(menu.getParentId(), ancestorIds);
        }
        // 查询祖先目录（排除已在列表中的菜单，避免重复）
        if (!ancestorIds.isEmpty()) {
            Set<Long> existingIds = pageMenus.stream().map(Menu::getId).collect(Collectors.toSet());
            ancestorIds.removeAll(existingIds);
            if (!ancestorIds.isEmpty()) {
                List<Menu> ancestors = menuMapper.selectList(new LambdaQueryWrapper<Menu>()
                        .in(Menu::getId, ancestorIds)
                        .eq(Menu::getDeleted, 0));
                pageMenus.addAll(ancestors);
            }
        }
        return buildTree(pageMenus);
    }

    private void collectAncestorIds(Long parentId, Set<Long> ancestorIds) {
        if (parentId == null || parentId == 0) return;
        ancestorIds.add(parentId);
        Menu parent = menuMapper.selectById(parentId);
        if (parent != null && parent.getParentId() != null && parent.getParentId() != 0) {
            collectAncestorIds(parent.getParentId(), ancestorIds);
        }
    }

    /**
     * 构建菜单树
     */
    private List<Map<String, Object>> buildTree(List<Menu> menus) {
        Map<Long, List<Menu>> parentMap = menus.stream()
                .collect(Collectors.groupingBy(Menu::getParentId));

        return buildChildren(0L, parentMap);
    }

    @Override
    @Transactional
    public void publishFormAsMenu(Long parentId, String formKey, String formName, String icon, Integer sort, String menuMode) {
        String code = "form:" + formKey;
        String mode = (menuMode != null && !menuMode.isBlank()) ? menuMode : "data";
        String pathPrefix = "render".equals(mode) ? "system/form/render/" : "system/form-data/";
        String componentPrefix = "render".equals(mode) ? "system/form/render" : "system/form/FormDataByFormKey";

        // 检查是否已有相同 code 的菜单（忽略软删除状态，避免唯一键冲突）
        Menu existingByCode = menuMapper.selectByCodeIgnoreDeleted(code);
        if (existingByCode != null && existingByCode.getDeleted() == 0) {
            throw new ServiceException("该表单已发布为菜单");
        }

        Long menuId;
        if (existingByCode != null && existingByCode.getDeleted() == 1) {
            // 恢复软删除的记录，避免唯一键冲突
            menuMapper.restoreMenu(existingByCode.getId(),
                    parentId != null ? parentId : 0L, formName, "C",
                    pathPrefix + formKey, componentPrefix,
                    icon != null ? icon : "document", formKey, mode,
                    sort != null ? sort : 0, 1, 1);
            menuId = existingByCode.getId();
        } else {
            // 创建新菜单记录
            Menu menu = new Menu();
            menu.setParentId(parentId != null ? parentId : 0L);
            menu.setName(formName);
            menu.setCode(code);
            menu.setType("C");
            menu.setPath(pathPrefix + formKey);
            menu.setComponent(componentPrefix);
            menu.setIcon(icon != null ? icon : "document");
            menu.setFormKey(formKey);
            menu.setMenuMode(mode);
            menu.setSort(sort != null ? sort : 0);
            menu.setVisible(1);
            menu.setStatus(1);
            menu.setDeleted(0);
            menuMapper.insert(menu);
            menuId = menu.getId();
        }

        // 确保超级管理员角色授权存在（role_id=1）
        RoleMenu existingRoleMenu = roleMenuMapper.selectOne(new LambdaQueryWrapper<RoleMenu>()
                .eq(RoleMenu::getRoleId, 1L)
                .eq(RoleMenu::getMenuId, menuId));
        if (existingRoleMenu == null) {
            RoleMenu roleMenu = new RoleMenu();
            roleMenu.setRoleId(1L);
            roleMenu.setMenuId(menuId);
            roleMenuMapper.insert(roleMenu);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> buildChildren(Long parentId, Map<Long, List<Menu>> parentMap) {
        List<Menu> children = parentMap.getOrDefault(parentId, Collections.emptyList());

        // 按 sort 和 id 排序确保顺序一致
        children.sort(java.util.Comparator.comparing(Menu::getSort).thenComparing(Menu::getId));

        return children.stream().map(menu -> {
            Map<String, Object> node = new LinkedHashMap<>();
            node.put("id", menu.getId());
            node.put("parentId", menu.getParentId());
            node.put("name", menu.getName());
            node.put("code", menu.getCode());
            node.put("type", menu.getType());
            node.put("path", menu.getPath());
            node.put("icon", menu.getIcon());
            node.put("component", menu.getComponent());
            node.put("formKey", menu.getFormKey());
            node.put("menuMode", menu.getMenuMode());
            node.put("sort", menu.getSort());
            node.put("visible", menu.getVisible());
            node.put("status", menu.getStatus());

            List<Map<String, Object>> childNodes = buildChildren(menu.getId(), parentMap);
            if (!childNodes.isEmpty()) {
                node.put("children", childNodes);
            }

            return node;
        }).collect(Collectors.toList());
    }
}
