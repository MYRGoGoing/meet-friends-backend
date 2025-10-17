package com.example.usercenter.config;

import com.example.usercenter.service.UserService;
import com.example.usercenter.ws.ChatEndPoint;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;
@Deprecated
@Configuration
@EnableWebSocket
public class WebsocketConfig {
    @Autowired
    private UserService userService;

    @Autowired(required = false)
    private RedisTemplate<String, String> redisTemplate;

    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }

    @PostConstruct
    public void init() {
        try {
            ChatEndPoint.setUserService(userService);
            if (redisTemplate != null) {
                ChatEndPoint.setRedisTemplate(redisTemplate);
                System.out.println("WebSocket Redis template initialized successfully");
            } else {
                System.out.println("Warning: Redis template is null, offline message storage will not work");
            }
            System.out.println("WebSocket configuration initialized successfully");
        } catch (Exception e) {
            System.err.println("Error initializing WebSocket configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
