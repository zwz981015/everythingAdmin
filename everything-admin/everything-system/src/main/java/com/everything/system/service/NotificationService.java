package com.everything.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.everything.system.entity.Notification;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 分页查询用户通知
     */
    IPage<Notification> pageByUser(Long userId, Integer isRead, int pageNum, int pageSize);

    /**
     * 创建通知
     */
    void create(Long userId, String title, String content, Integer type);

    /**
     * 标记单条通知为已读
     */
    void markAsRead(Long id, Long userId);

    /**
     * 标记用户所有通知为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 统计用户未读通知数
     */
    long countUnread(Long userId);

    /**
     * 删除通知（软删除）
     */
    void delete(Long id, Long userId);
}
