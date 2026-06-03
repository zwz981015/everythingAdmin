package com.everything.common.security;

import lombok.Data;
import java.io.Serializable;
import java.util.Set;

/**
 * 登录用户信息
 */
@Data
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 部门ID
     */
    private Long deptId;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 角色ID集合
     */
    private Set<Long> roleIds;

    /**
     * 角色名称集合
     */
    private Set<String> roleNames;

    /**
     * 权限集合
     */
    private Set<String> permissions;

    /**
     * 菜单集合
     */
    private Set<String> menus;

    /**
     * 数据范围: 1=全部, 2=本人, 3=本部门, 4=本部门及以下, 5=自定义
     */
    private Integer dataScope;

    /**
     * 自定义数据权限部门ID集合
     */
    private Set<Long> customDeptIds;

    /**
     * 登录Token
     */
    private String token;
}
