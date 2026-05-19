package com.everything.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.everything.common.result.Result;
import com.everything.common.security.SecurityUtils;
import com.everything.system.entity.Notification;
import com.everything.system.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 通知控制器
 */
@Tag(name = "通知管理")
@RestController
@RequestMapping("/system/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * 分页查询当前用户的通知
     */
    @Operation(summary = "分页查询当前用户通知")
    @GetMapping("/list")
    public Result<IPage<Notification>> list(
            @RequestParam(required = false) Integer isRead,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Long userId = SecurityUtils.getUserId();
        IPage<Notification> page = notificationService.pageByUser(userId, isRead, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 查询当前用户未读通知数
     */
    @Operation(summary = "查询当前用户未读通知数")
    @GetMapping("/unread-count")
    public Result<Map<String, Long>> unreadCount() {
        Long userId = SecurityUtils.getUserId();
        long count = notificationService.countUnread(userId);
        return Result.success(Map.of("count", count));
    }

    /**
     * 创建通知（管理员发送系统通知）
     */
    @Operation(summary = "创建通知")
    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> body) {
        Long userId = Long.valueOf(body.get("userId").toString());
        String title = (String) body.get("title");
        String content = (String) body.get("content");
        Integer type = body.get("type") != null ? Integer.valueOf(body.get("type").toString()) : 1;
        notificationService.create(userId, title, content, type);
        return Result.success("创建成功");
    }

    /**
     * 标记单条通知为已读
     */
    @Operation(summary = "标记通知为已读")
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        notificationService.markAsRead(id, userId);
        return Result.success("操作成功");
    }

    /**
     * 标记所有通知为已读
     */
    @Operation(summary = "标记所有通知为已读")
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead() {
        Long userId = SecurityUtils.getUserId();
        notificationService.markAllAsRead(userId);
        return Result.success("操作成功");
    }

    /**
     * 删除通知
     */
    @Operation(summary = "删除通知")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        notificationService.delete(id, userId);
        return Result.success("删除成功");
    }
}
