package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.Role;
import com.everything.system.model.excel.RoleExcelModel;
import java.util.List;
import java.util.Map;

/**
 * 角色服务接口
 */
public interface RoleService {

    /**
     * 分页查询角色列表
     */
    Page<Role> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 根据ID查询角色
     */
    Role getById(Long id);

    /**
     * 创建角色
     */
    void create(Role role);

    /**
     * 更新角色
     */
    void update(Role role);

    /**
     * 删除角色
     */
    void delete(Long id);

    /**
     * 分配菜单权限
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 获取角色菜单ID列表
     */
    List<Long> getMenuIds(Long roleId);

    /**
     * 切换角色状态
     */
    void toggleStatus(Long id, Integer status);

    /**
     * 批量删除角色
     */
    void batchDelete(List<Long> ids);

    /**
     * 导出角色列表
     */
    List<RoleExcelModel> exportRoles();
}
