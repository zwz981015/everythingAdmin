package com.everything.system.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.everything.system.entity.Notification;
import com.everything.system.mapper.NotificationMapper;
import com.everything.system.service.impl.NotificationServiceImpl;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationService WebSocket 推送测试")
class NotificationServiceWsTest {

    @Mock
    private NotificationMapper notificationMapper;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    private NotificationServiceImpl notificationService;

    @BeforeEach
    void setUp() {
        // Initialize MyBatis-Plus lambda cache for Notification entity
        TableInfoHelper.initTableInfo(
                new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                Notification.class);
        notificationService = new NotificationServiceImpl(notificationMapper, messagingTemplate);
    }

    @Test
    @DisplayName("create - 创建通知后通过 WebSocket 推送给目标用户")
    void create_sendsWebSocketNotificationToTargetUser() {
        // Given
        Long userId = 42L;
        String title = "系统维护通知";
        String content = "系统将于今晚22:00进行维护";
        int type = 1;

        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        // When
        notificationService.create(userId, title, content, type);

        // Then - verify DB insert
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).insert(captor.capture());
        Notification saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getTitle()).isEqualTo(title);
        assertThat(saved.getContent()).isEqualTo(content);
        assertThat(saved.getType()).isEqualTo(type);
        assertThat(saved.getIsRead()).isEqualTo(0);

        // Then - verify WebSocket push
        verify(messagingTemplate).convertAndSendToUser(
                eq(userId.toString()),
                eq("/queue/notifications"),
                any(Notification.class)
        );
    }

    @Test
    @DisplayName("create - type 为 null 时默认使用类型 1")
    void create_nullType_defaultsToOne() {
        // Given
        when(notificationMapper.insert(any(Notification.class))).thenReturn(1);

        // When
        notificationService.create(1L, "title", "content", null);

        // Then
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationMapper).insert(captor.capture());
        assertThat(captor.getValue().getType()).isEqualTo(1);

        // WebSocket push still happens
        verify(messagingTemplate).convertAndSendToUser(
                eq("1"), eq("/queue/notifications"), any(Notification.class));
    }

    @Test
    @DisplayName("markAsRead - 不触发 WebSocket 推送")
    void markAsRead_noWebSocketPush() {
        // Given
        when(notificationMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        // When
        notificationService.markAsRead(1L, 1L);

        // Then - no WebSocket interaction
        verifyNoInteractions(messagingTemplate);
    }

    @Test
    @DisplayName("markAllAsRead - 不触发 WebSocket 推送")
    void markAllAsRead_noWebSocketPush() {
        // Given
        when(notificationMapper.update(any(), any(LambdaUpdateWrapper.class))).thenReturn(1);

        // When
        notificationService.markAllAsRead(1L);

        // Then
        verifyNoInteractions(messagingTemplate);
    }

    @Test
    @DisplayName("countUnread - 不触发 WebSocket 推送")
    void countUnread_noWebSocketPush() {
        // Given
        when(notificationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(5L);

        // When
        long count = notificationService.countUnread(1L);

        // Then
        assertThat(count).isEqualTo(5);
        verifyNoInteractions(messagingTemplate);
    }
}
