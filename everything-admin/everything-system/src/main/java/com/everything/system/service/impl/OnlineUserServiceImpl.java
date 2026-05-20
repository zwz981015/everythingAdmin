package com.everything.system.service.impl;

import com.everything.common.security.LoginUser;
import com.everything.common.security.SecurityUtils;
import com.everything.system.service.OnlineUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 在线用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnlineUserServiceImpl implements OnlineUserService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String TOKEN_PREFIX = "admin:token:";

    @Override
    public List<LoginUser> getOnlineUsers() {
        Set<String> keys = redisTemplate.keys(TOKEN_PREFIX + "*");
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }
        List<LoginUser> users = new ArrayList<>();
        for (String key : keys) {
            Object obj = redisTemplate.opsForValue().get(key);
            if (obj instanceof LoginUser) {
                users.add((LoginUser) obj);
            }
        }
        return users;
    }

    @Override
    public int getOnlineCount() {
        Set<String> keys = redisTemplate.keys(TOKEN_PREFIX + "*");
        return keys == null ? 0 : keys.size();
    }

    @Override
    public void forceLogout(String token) {
        redisTemplate.delete(TOKEN_PREFIX + token);
        log.info("强制下线用户: {}", SecurityUtils.maskToken(token));
    }

    @Override
    public List<LoginUser> searchByUsername(String username) {
        return getOnlineUsers().stream()
                .filter(user -> user.getUsername() != null &&
                        user.getUsername().contains(username))
                .collect(Collectors.toList());
    }
}
