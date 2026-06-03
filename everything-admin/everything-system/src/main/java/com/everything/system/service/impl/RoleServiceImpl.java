package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Role;
import com.everything.system.entity.RoleMenu;
import com.everything.system.mapper.RoleMapper;
import com.everything.system.mapper.RoleMenuMapper;
import com.everything.system.model.excel.RoleExcelModel;
import com.everything.system.service.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public Page<Role> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
            String name = (String) query.get("name");
            String code = (String) query.get("code");
            Integer status = query.get("status") != null
                    ? Integer.parseInt(query.get("status").toString()) : null;

            if (name != null && !name.isBlank()) {
                wrapper.like(Role::getName, name);
            }
            if (code != null && !code.isBlank()) {
                wrapper.eq(Role::getCode, code);
            }
            if (status != null) {
                wrapper.eq(Role::getStatus, status);
            }
        }

        wrapper.orderByDesc(Role::getCreateTime);
        return roleMapper.selectPage(page, wrapper);
    }

    @Override
    public Role getById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        return role;
    }

    @Override
    @Transactional
    public void create(Role role) {
        // 检查角色编码唯一性
        if (role.getCode() != null && !role.getCode().isBlank()) {
            Role exist = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                    .eq(Role::getCode, role.getCode())
                    .eq(Role::getDeleted, 0));
            if (exist != null) {
                throw new ServiceException("角色编码已存在");
            }
        }

        roleMapper.insert(role);
    }

    @Override
    @Transactional
    public void update(Role role) {
        Role exist = roleMapper.selectById(role.getId());
        if (exist == null) {
            throw new ServiceException("角色不存在");
        }

        // 检查角色编码唯一性
        if (role.getCode() != null && !role.getCode().isBlank()) {
            Role duplicate = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                    .eq(Role::getCode, role.getCode())
                    .eq(Role::getDeleted, 0)
                    .ne(Role::getId, role.getId()));
            if (duplicate != null) {
                throw new ServiceException("角色编码已存在");
            }
        }

        roleMapper.updateById(role);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }

        // 删除角色菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>()
                .eq(RoleMenu::getRoleId, id));

        roleMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }

        // 删除原有菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>()
                .eq(RoleMenu::getRoleId, roleId));

        // 添加新菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                RoleMenu roleMenu = new RoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            }
        }
    }

    @Override
    public List<Long> getMenuIds(Long roleId) {
        List<RoleMenu> roleMenus = roleMenuMapper.selectList(new LambdaQueryWrapper<RoleMenu>()
                .eq(RoleMenu::getRoleId, roleId));
        return roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .collect(Collectors.toList());
    }

    @Override
    public void toggleStatus(Long id, Integer status) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new ServiceException("角色不存在");
        }
        if (status != 0 && status != 1) {
            throw new ServiceException("状态值无效");
        }
        role.setStatus(status);
        roleMapper.updateById(role);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的角色");
        }
        roleMapper.deleteBatchIds(ids);
        // 删除角色菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<RoleMenu>()
                .in(RoleMenu::getRoleId, ids));
    }

    @Override
    public List<RoleExcelModel> exportRoles() {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getDeleted, 0);
        wrapper.orderByAsc(Role::getSort);
        List<Role> roles = roleMapper.selectList(wrapper);

        return roles.stream().map(role -> new RoleExcelModel(
                role.getName(),
                role.getCode(),
                role.getDescription(),
                role.getSort(),
                role.getStatus()
        )).collect(Collectors.toList());
    }
}
