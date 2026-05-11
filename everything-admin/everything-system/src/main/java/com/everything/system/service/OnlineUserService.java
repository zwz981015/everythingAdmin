package com.everything.system.service;

import com.everything.common.security.LoginUser;

import java.util.List;

/**
 * 在线用户服务接口
 */
public interface OnlineUserService {

    /**
     * 获取所有在线用户
     */
    List<LoginUser> getOnlineUsers();

    /**
     * 获取在线用户数量
     */
    int getOnlineCount();

    /**
     * 强制下线
     */
    void forceLogout(String token);

    /**
     * 根据用户名搜索在线用户
     */
    List<LoginUser> searchByUsername(String username);
}
