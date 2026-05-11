package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.ExcelResultVO;
import com.everything.system.entity.User;
import com.everything.system.model.excel.UserExcelModel;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 分页查询用户列表
     */
    Page<User> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 根据ID查询用户
     */
    User getById(Long id);

    /**
     * 创建用户
     */
    void create(User user);

    /**
     * 更新用户
     */
    void update(User user);

    /**
     * 删除用户
     */
    void delete(Long id);

    /**
     * 分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 重置密码
     */
    String resetPassword(Long userId);

    /**
     * 获取用户角色ID列表
     */
    List<Long> getRoleIds(Long userId);

    /**
     * 切换用户状态
     */
    void toggleStatus(Long id, Integer status);

    /**
     * 批量删除用户
     */
    void batchDelete(List<Long> ids);

    /**
     * 导出用户列表
     */
    List<UserExcelModel> exportUsers();

    /**
     * 导入用户列表
     */
    ExcelResultVO importUsers(InputStream inputStream);
}
