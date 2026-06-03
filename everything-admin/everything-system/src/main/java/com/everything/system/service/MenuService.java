package com.everything.system.service;

import com.everything.system.entity.Menu;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单服务接口
 */
public interface MenuService {

    /**
     * 获取菜单树
     */
    List<Map<String, Object>> treeList();

    /**
     * 根据ID查询菜单
     */
    Menu getById(Long id);

    /**
     * 创建菜单
     */
    void create(Menu menu);

    /**
     * 更新菜单
     */
    void update(Menu menu);

    /**
     * 删除菜单
     */
    void delete(Long id);

    /**
     * 根据角色ID获取菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);

    /**
     * 根据角色ID列表获取用户菜单树
     */
    List<Map<String, Object>> getUserMenus(Set<Long> roleIds);

    /**
     * 发布表单为菜单
     */
    void publishFormAsMenu(Long parentId, String formKey, String formName, String icon, Integer sort, String menuMode);
}
