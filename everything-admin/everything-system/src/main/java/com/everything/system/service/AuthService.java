package com.everything.system.service;

import java.util.Map;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果（包含token和用户信息）
     */
    Map<String, Object> login(String username, String password);

    /**
     * 用户登录（带验证码）
     * @param username 用户名
     * @param password 密码
     * @param captchaKey 验证码key
     * @param captchaCode 验证码
     * @return 登录结果（包含token和用户信息）
     */
    Map<String, Object> login(String username, String password, String captchaKey, String captchaCode);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    Map<String, Object> getUserInfo();

    /**
     * 修改密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(String oldPassword, String newPassword);

    /**
     * 更新个人资料
     * @param nickname 昵称
     * @param email 邮箱
     * @param phone 手机号
     * @param avatar 头像URL
     * @param gender 性别
     */
    void updateProfile(String nickname, String email, String phone, String avatar, String gender);
}
