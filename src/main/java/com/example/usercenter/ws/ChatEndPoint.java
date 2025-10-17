package com.example.usercenter.ws;

import com.alibaba.fastjson2.JSON;
import com.example.usercenter.config.GetHttpSessionConfig;
import com.example.usercenter.model.entity.User;
import com.example.usercenter.service.UserService;
import com.example.usercenter.utils.MessageUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Deprecated
@ServerEndpoint(value = "/chat", configurator = GetHttpSessionConfig.class)
@Component
public class ChatEndPoint {
    // Store online users: key is userAccount, value is their WebSocket session
    private static final Map<String, Session> onlineUsers = new ConcurrentHashMap<>();
    private static final Map<String, String> usernames = new ConcurrentHashMap<>();
    private static UserService userService;
    private static org.springframework.data.redis.core.RedisTemplate<String, String> redisTemplate;
    private HttpSession httpSession;
    private String userAccount;
    private String username;
    private boolean isLoggedIn;

    public static void setUserService(UserService service) {
        userService = service;
    }

    public static void setRedisTemplate(org.springframework.data.redis.core.RedisTemplate<String, String> template) {
        redisTemplate = template;
    }

    /**
     * Called when a WebSocket connection is established
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        // Get HttpSession and user information
        this.httpSession = (HttpSession) config.getUserProperties().get(HttpSession.class.getName());
        
        // 检查HttpSession是否为空
        if (this.httpSession != null) {
            this.userAccount = (String) this.httpSession.getAttribute("userAccount");
            this.isLoggedIn = (this.userAccount != null);
        } else {
            this.userAccount = null;
            this.isLoggedIn = false;
        }
        
        // 如果用户未登录，生成一个临时会话ID作为标识
        if (!this.isLoggedIn) {
            this.userAccount = "user_" + session.getId();
            this.username = "游客_" + session.getId().substring(0, 6);
        } else {
            // 获取用户名
            User user = userService.getSafetyUser(userService.lambdaQuery()
                .eq(User::getUserAccount, this.userAccount)
                .one());
            if (user != null) {
                this.username = user.getUsername();
            } else {
                this.username = this.userAccount;
            }
        }
        
        System.out.println("WebSocket onOpen - User connecting: " + this.username + "(" + this.userAccount + ")");
        if (this.httpSession != null) {
            System.out.println("Current session ID: " + this.httpSession.getId());
        } else {
            System.out.println("HttpSession is null - using WebSocket session ID: " + session.getId());
        }
        
        // Store user's session and username
        onlineUsers.put(this.userAccount, session);
        usernames.put(this.userAccount, this.username);
        System.out.println("Current online users: " + usernames);
        
        // 只有登录用户才广播上线消息
        if (this.isLoggedIn) {
            // 检查并发送离线消息
            checkAndSendOfflineMessages();
            
            // Broadcast to all users that a new user has joined
            String message = MessageUtils.getSystemMessage(this.username + " joined the chat");
            broadcastAllUsers(message);
            
            // Send current online users list to all users
            broadcastUserList();
        }
    }

    /**
     * Broadcast the current online users list to all connected users
     */
    private void broadcastUserList() {
        // 只广播已登录的用户列表
        String userListMessage = MessageUtils.getSystemMessage("Online users: " + 
            onlineUsers.keySet().stream()
                .filter(user -> !user.startsWith("user_"))
                .map(usernames::get)
                .collect(java.util.stream.Collectors.joining(", ")));
        broadcastAllUsers(userListMessage);
    }

    /**
     * Handle incoming messages
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        try {
            // 未登录用户不能发送消息
            if (!this.isLoggedIn) {
                String errorMsg = MessageUtils.getSystemMessage("Please login to send messages");
                session.getBasicRemote().sendText(errorMsg);
                return;
            }

            System.out.println("Received message from " + this.username + ": " + message);
            
            // Parse the message
            Map<String, Object> messageMap = JSON.parseObject(message);
            String toUser = (String) messageMap.get("to");
            Object content = messageMap.get("content");

            System.out.println("Message to: " + toUser + ", content: " + content);
            System.out.println("Current online users: " + usernames);

            // Format the message with username
            String formattedMessage = MessageUtils.getMessage(false, this.username, content);

            if ("all".equals(toUser)) {
                // Broadcast to all users
                broadcastAllUsers(formattedMessage);
            } else {
                // Send to specific user
                Session toSession = null;
                String toUserAccount = null;
                // Try to find the user session by username or userAccount (case-insensitive)
                for (Map.Entry<String, Session> entry : onlineUsers.entrySet()) {
                    String username = usernames.get(entry.getKey());
                    if (entry.getKey().equalsIgnoreCase(toUser) || 
                        (username != null && username.equalsIgnoreCase(toUser))) {
                        toSession = entry.getValue();
                        toUserAccount = entry.getKey();
                        break;
                    }
                }

                if (toSession != null && toSession.isOpen()) {
                    toSession.getBasicRemote().sendText(formattedMessage);
                    // Also send back to sender if it's not the same user
                    if (!this.userAccount.equalsIgnoreCase(toUserAccount)) {
                        session.getBasicRemote().sendText(formattedMessage);
                    }
                } else {
                    // Store offline message for future delivery
                    storeOfflineMessage(toUser, formattedMessage);
                    // Inform sender that the message will be delivered when user comes online
                    String infoMsg = MessageUtils.getSystemMessage("Message will be delivered to " + toUser + " when they come online");
                    session.getBasicRemote().sendText(infoMsg);
                }
            }
        } catch (Exception e) {
            try {
                System.err.println("Error processing message: " + e.getMessage());
                e.printStackTrace();
                String errorMsg = MessageUtils.getSystemMessage("Error processing message: " + e.getMessage());
                session.getBasicRemote().sendText(errorMsg);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * Check and send offline messages for the current user
     */
    private void checkAndSendOfflineMessages() {
        try {
            if (redisTemplate != null && this.userAccount != null) {
                String key = "offline_messages:" + this.userAccount;
                java.util.List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
                if (messages != null && !messages.isEmpty()) {
                    System.out.println("Found " + messages.size() + " offline messages for " + this.userAccount);
                    for (String message : messages) {
                        // 发送离线消息给当前用户
                        Session currentSession = onlineUsers.get(this.userAccount);
                        if (currentSession != null && currentSession.isOpen()) {
                            currentSession.getBasicRemote().sendText(message);
                        }
                    }
                    // 清空离线消息
                    redisTemplate.delete(key);
                    System.out.println("Cleared offline messages for " + this.userAccount);
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking offline messages: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Store offline message for future delivery
     */
    private void storeOfflineMessage(String toUser, String message) {
        try {
            if (redisTemplate != null) {
                String key = "offline_messages:" + toUser;
                redisTemplate.opsForList().rightPush(key, message);
                // 设置过期时间为7天
                redisTemplate.expire(key, java.time.Duration.ofDays(7));
                System.out.println("Stored offline message for " + toUser + " in Redis");
            } else {
                System.out.println("Redis not available, offline message for " + toUser + " not stored: " + message);
            }
        } catch (Exception e) {
            System.err.println("Error storing offline message: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handle WebSocket connection closure
     */
    @OnClose
    public void onClose(Session session) {
        if (this.userAccount != null) {
            // Remove user from online users
            onlineUsers.remove(this.userAccount);
            usernames.remove(this.userAccount);
            System.out.println("User disconnected: " + this.username);
            System.out.println("Remaining online users: " + usernames);
            
            // 只有登录用户才广播下线消息
            if (this.isLoggedIn) {
                // Broadcast user departure
                String message = MessageUtils.getSystemMessage(this.username + " left the chat");
                broadcastAllUsers(message);
                
                // Update online users list
                broadcastUserList();
            }
        }
    }

    /**
     * Handle WebSocket errors
     */
    @OnError
    public void onError(Session session, Throwable error) {
        System.err.println("WebSocket error for user " + this.username + ": " + error.getMessage());
        error.printStackTrace();
        try {
            String errorMsg = MessageUtils.getSystemMessage("Error: " + error.getMessage());
            session.getBasicRemote().sendText(errorMsg);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Broadcast message to all online users
     */
    private void broadcastAllUsers(String message) {
        System.out.println("Broadcasting message to all users: " + message);
        System.out.println("Current online users: " + usernames);
        
        onlineUsers.values().forEach(userSession -> {
            try {
                if (userSession.isOpen()) {
                    userSession.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * Get current online users list
     */
    public static java.util.List<String> getOnlineUsers() {
        return new java.util.ArrayList<>(usernames.values());
    }

    /**
     * Get current online user accounts
     */
    public static java.util.List<String> getOnlineUserAccounts() {
        return new java.util.ArrayList<>(onlineUsers.keySet());
    }
}

