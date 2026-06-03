package com.everything.system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.annotation.DataScope;
import com.everything.common.exception.ServiceException;
import com.everything.common.result.ExcelResultVO;
import com.everything.system.aspect.DataScopeAspect;
import com.everything.system.entity.User;
import com.everything.system.entity.UserRole;
import com.everything.system.entity.Dept;
import com.everything.system.entity.DictItem;
import com.everything.system.mapper.UserMapper;
import com.everything.system.mapper.UserRoleMapper;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.model.excel.UserExcelModel;
import com.everything.system.service.UserService;
import com.everything.system.service.DictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.HashMap;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;
    private final DeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;
    private final DictService dictService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @DataScope(deptAlias = "d", userAlias = "u")
    @Override
    public Page<User> pageList(java.util.Map<String, Object> query, int pageNum, int pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
            String username = (String) query.get("username");
            String nickname = (String) query.get("nickname");
            Integer status = query.get("status") != null ? Integer.parseInt(query.get("status").toString()) : null;
            Long deptId = query.get("deptId") != null ? Long.parseLong(query.get("deptId").toString()) : null;

            if (username != null && !username.isBlank()) {
                wrapper.like(User::getUsername, username);
            }
            if (nickname != null && !nickname.isBlank()) {
                wrapper.like(User::getNickname, nickname);
            }
            if (status != null) {
                wrapper.eq(User::getStatus, status);
            }
            if (deptId != null) {
                wrapper.eq(User::getDeptId, deptId);
            }
            String gender = (String) query.get("gender");
            if (gender != null && !gender.isBlank()) {
                wrapper.eq(User::getGender, gender);
            }
        }

        // ORDER BY 已在 UserMapper.xml 中定义，避免 sqlSegment 包含 ORDER BY 导致 COUNT 查询语法错误

        // 应用数据权限条件
        String dataScopeCondition = DataScopeAspect.getDataScopeCondition();
        if (dataScopeCondition != null && !dataScopeCondition.isEmpty()) {
            wrapper.apply(dataScopeCondition.replace("AND ", ""));
        }

        // 使用带部门关联的查询
        Page<User> result = userMapper.selectPageWithDept(page, wrapper);

        // 批量查询部门信息，避免N+1问题
        List<Long> deptIds = result.getRecords().stream()
                .map(User::getDeptId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Dept> deptMap = deptIds.isEmpty() ? Map.of() :
                deptMapper.selectBatchIds(deptIds).stream()
                        .collect(Collectors.toMap(Dept::getId, d -> d));

        // 填充部门名称
        for (User user : result.getRecords()) {
            if (user.getDeptId() != null) {
                Dept dept = deptMap.get(user.getDeptId());
                if (dept != null) {
                    user.setDeptName(dept.getName());
                }
            }
        }

        // 获取性别字典标签
        Map<String, String> genderLabels = getDictLabels("sys_gender");
        for (User user : result.getRecords()) {
            String genderVal = user.getGender();
            user.setGender(genderLabels.getOrDefault(genderVal, "-"));
        }

        return result;
    }

    @Override
    public User getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return user;
    }

    @Override
    @Transactional
    public void create(User user) {
        // 检查用户名唯一性
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername())
                .eq(User::getDeleted, 0));
        if (existUser != null) {
            throw new ServiceException("用户名已存在");
        }

        // 密码加密
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        userMapper.insert(user);
    }

    @Override
    @Transactional
    public void update(User user) {
        User existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw new ServiceException("用户不存在");
        }

        // 如果修改了用户名，检查唯一性
        if (user.getUsername() != null && !user.getUsername().equals(existUser.getUsername())) {
            User duplicate = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, user.getUsername())
                    .eq(User::getDeleted, 0)
                    .ne(User::getId, user.getId()));
            if (duplicate != null) {
                throw new ServiceException("用户名已存在");
            }
        }

        // 使用 LambdaUpdateWrapper 精确指定更新字段，避免误更新密码
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getId, user.getId());
        if (user.getUsername() != null) wrapper.set(User::getUsername, user.getUsername());
        if (user.getNickname() != null) wrapper.set(User::getNickname, user.getNickname());
        if (user.getEmail() != null) wrapper.set(User::getEmail, user.getEmail());
        if (user.getPhone() != null) wrapper.set(User::getPhone, user.getPhone());
        if (user.getGender() != null) wrapper.set(User::getGender, user.getGender());
        if (user.getAvatar() != null) wrapper.set(User::getAvatar, user.getAvatar());
        if (user.getStatus() != null) wrapper.set(User::getStatus, user.getStatus());
        if (user.getDeptId() != null) wrapper.set(User::getDeptId, user.getDeptId());
        userMapper.update(null, wrapper);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        userMapper.deleteById(id);

        // 删除用户角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, id));
    }

    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        // 删除原有角色关联
        userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId));

        // 添加新角色关联
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                UserRole userRole = new UserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
    }

    @Override
    @Transactional
    public String resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        String newPassword = generateSecurePassword();
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        return newPassword;
    }

    private String generateSecurePassword() {
        String chars = "ABCDEFGHJKMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())));
        }
        return password.toString();
    }

    @Override
    public List<Long> getRoleIds(Long userId) {
        List<UserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<UserRole>()
                .eq(UserRole::getUserId, userId));
        return userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
    }

    @Override
    public void toggleStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        if (status != 0 && status != 1) {
            throw new ServiceException("状态值无效");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的用户");
        }
        // 过滤掉当前登录用户（防止删除自己）
        Long currentUserId = com.everything.common.security.SecurityUtils.getUserId();
        ids = ids.stream()
                .filter(id -> !id.equals(currentUserId))
                .collect(Collectors.toList());
        if (!ids.isEmpty()) {
            userMapper.deleteBatchIds(ids);
            // 删除用户角色关联
            userRoleMapper.delete(new LambdaQueryWrapper<UserRole>()
                    .in(UserRole::getUserId, ids));
        }
    }

    @Override
    public List<UserExcelModel> exportUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDeleted, 0);
        wrapper.orderByDesc(User::getCreateTime);
        List<User> users = userMapper.selectList(wrapper);

        // 获取字典项缓存
        Map<String, String> genderLabels = getDictLabels("sys_gender");
        Map<String, String> statusLabels = getDictLabels("sys_status");

        // 批量查询部门信息，避免 N+1 查询
        List<Long> deptIds = users.stream()
                .map(User::getDeptId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, Dept> deptMap = deptIds.isEmpty() ? Map.of() :
                deptMapper.selectBatchIds(deptIds).stream()
                        .collect(Collectors.toMap(Dept::getId, d -> d));

        return users.stream().map(user -> {
            UserExcelModel model = new UserExcelModel();
            model.setUsername(user.getUsername());
            model.setNickname(user.getNickname());
            model.setEmail(user.getEmail());
            model.setPhone(user.getPhone());
            // 性别从字典获取
            String genderVal = user.getGender();
            model.setGender(genderLabels.getOrDefault(genderVal, "-"));
            // 部门名称（从批量查询的缓存中获取）
            if (user.getDeptId() != null) {
                Dept dept = deptMap.get(user.getDeptId());
                model.setDeptName(dept != null ? dept.getName() : "");
            } else {
                model.setDeptName("");
            }
            // 状态从字典获取
            String statusVal = user.getStatus() != null ? String.valueOf(user.getStatus()) : null;
            model.setStatus(statusLabels.getOrDefault(statusVal, "-"));
            return model;
        }).collect(Collectors.toList());
    }

    /**
     * 获取字典标签映射
     */
    private Map<String, String> getDictLabels(String dictCode) {
        List<DictItem> items = dictService.getItemsByCode(dictCode);
        Map<String, String> labelMap = new HashMap<>();
        for (DictItem item : items) {
            labelMap.put(item.getValue(), item.getLabel());
        }
        return labelMap;
    }

    @Override
    public ExcelResultVO importUsers(InputStream inputStream) {
        List<String> errors = new ArrayList<>();
        int successRows = 0;
        int totalRows = 0;

        try {
            List<UserExcelModel> models = EasyExcel.read(inputStream)
                    .head(UserExcelModel.class)
                    .sheet()
                    .doReadSync();

            totalRows = models.size();

            // 获取字典项缓存 (label -> value 反向映射)
            Map<String, String> genderValues = getDictValueByLabel("sys_gender");
            Map<String, String> statusValues = getDictValueByLabel("sys_status");

            for (int i = 0; i < models.size(); i++) {
                UserExcelModel model = models.get(i);
                try {
                    // 检查用户名是否已存在
                    User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, model.getUsername())
                            .eq(User::getDeleted, 0));
                    if (existUser != null) {
                        errors.add("第" + (i + 2) + "行: 用户名[" + model.getUsername() + "]已存在");
                        continue;
                    }

                    // 创建用户
                    User user = new User();
                    user.setUsername(model.getUsername());
                    user.setNickname(model.getNickname());
                    user.setEmail(model.getEmail());
                    user.setPhone(model.getPhone());
                    // 性别从字典获取值
                    String genderLabel = model.getGender();
                    user.setGender(genderValues.getOrDefault(genderLabel, null));
                    // 部门名称转ID
                    String deptName = model.getDeptName();
                    if (deptName != null && !deptName.isBlank()) {
                        Dept dept = deptMapper.selectOne(new LambdaQueryWrapper<Dept>()
                                .eq(Dept::getName, deptName)
                                .eq(Dept::getDeleted, 0));
                        user.setDeptId(dept != null ? dept.getId() : null);
                    }
                    // 状态从字典获取值
                    String statusLabel = model.getStatus();
                    String statusVal = statusValues.get(statusLabel);
                    user.setStatus(statusVal != null ? Integer.parseInt(statusVal) : 1);
                    // 设置随机默认密码
                    user.setPassword(passwordEncoder.encode(generateSecurePassword()));
                    userMapper.insert(user);
                    successRows++;
                } catch (Exception e) {
                    errors.add("第" + (i + 2) + "行: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            return ExcelResultVO.fail("Excel文件解析失败: " + e.getMessage(), 0, null);
        }

        if (errors.isEmpty()) {
            return ExcelResultVO.success(totalRows, successRows);
        } else {
            return ExcelResultVO.success(totalRows, successRows, errors);
        }
    }

    /**
     * 获取字典值映射 (label -> value)
     */
    private Map<String, String> getDictValueByLabel(String dictCode) {
        List<DictItem> items = dictService.getItemsByCode(dictCode);
        Map<String, String> valueMap = new HashMap<>();
        for (DictItem item : items) {
            valueMap.put(item.getLabel(), item.getValue());
        }
        return valueMap;
    }
}
