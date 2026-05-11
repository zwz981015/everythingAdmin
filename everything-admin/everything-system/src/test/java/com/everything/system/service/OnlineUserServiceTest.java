package com.everything.system.service;

import com.everything.common.security.LoginUser;
import com.everything.system.service.impl.OnlineUserServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OnlineUserServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private OnlineUserServiceImpl onlineUserService;

    @Test
    void getOnlineUsers_shouldReturnEmptyList_whenNoUsersOnline() {
        when(redisTemplate.keys(anyString())).thenReturn(Set.of());

        var result = onlineUserService.getOnlineUsers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(redisTemplate).keys("admin:token:*");
    }

    @Test
    void getOnlineUsers_shouldReturnUsers_whenUsersOnline() {
        LoginUser user = new LoginUser();
        user.setUserId(1L);
        user.setUsername("admin");
        user.setNickname("管理员");

        when(redisTemplate.keys(anyString())).thenReturn(Set.of("admin:token:token1"));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("admin:token:token1")).thenReturn(user);

        var result = onlineUserService.getOnlineUsers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("admin", result.get(0).getUsername());
    }

    @Test
    void forceLogout_shouldDeleteToken() {
        String token = "test-token";
        when(redisTemplate.delete("admin:token:" + token)).thenReturn(true);

        onlineUserService.forceLogout(token);

        verify(redisTemplate).delete("admin:token:" + token);
    }

    @Test
    void getOnlineCount_shouldReturnCount() {
        when(redisTemplate.keys(anyString())).thenReturn(Set.of(
            "admin:token:token1",
            "admin:token:token2",
            "admin:token:token3"
        ));

        var count = onlineUserService.getOnlineCount();

        assertEquals(3, count);
    }
}
