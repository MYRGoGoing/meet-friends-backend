package com.example.usercenter.config;

import com.example.usercenter.service.ChatService;
import com.example.usercenter.service.UserService;
import com.example.usercenter.ws.EnhancedChatEndPoint;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * WebSocket服务配置类
 */
@Component
public class WebSocketServiceConfig {

    @Autowired
    private UserService userService;

    @Autowired
    private ChatService chatService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @PostConstruct
    public void init() {
        // 初始化WebSocket端点的静态服务
        EnhancedChatEndPoint.setUserService(userService);
        EnhancedChatEndPoint.setChatService(chatService);
        EnhancedChatEndPoint.setRedisTemplate(redisTemplate);
    }
}

