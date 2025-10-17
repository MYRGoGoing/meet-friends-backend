package com.example.usercenter.ws;

import com.alibaba.fastjson2.JSON;
import com.example.usercenter.config.GetHttpSessionConfig;
import com.example.usercenter.model.entity.Chat;
import com.example.usercenter.model.entity.ChatMessage;
import com.example.usercenter.model.entity.User;
import com.example.usercenter.service.ChatService;
import com.example.usercenter.service.UserService;
import com.example.usercenter.utils.MessageUtils;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 增强版聊天端点 - 整合了数据库持久化功能
 */
@ServerEndpoint(value = "/enhanced-chat", configurator = GetHttpSessionConfig.class)
@Component
public class EnhancedChatEndPoint {
    // 存储在线用户: key是userAccount, value是他们的WebSocket会话
    private static final Map<String, Session> onlineUsers = new ConcurrentHashMap<>();
    private static final Map<String, String> usernames = new ConcurrentHashMap<>();
    private static final Map<String, Long> userIds = new ConcurrentHashMap<>();
    
    private static UserService userService;
    private static ChatService chatService;
    private static org.springframework.data.redis.core.RedisTemplate<String, String> redisTemplate;
    
    private HttpSession httpSession;
    private String userAccount;
    private String username;
    private Long userId;
    private boolean isLoggedIn;

    public static void setUserService(UserService service) {
        userService = service;
    }

    public static void setChatService(ChatService service) {
        chatService = service;
    }

    public static void setRedisTemplate(org.springframework.data.redis.core.RedisTemplate<String, String> template) {
        redisTemplate = template;
    }

    /**
     * WebSocket连接建立时调用
     */
    @OnOpen
    public void onOpen(Session session, EndpointConfig config) {
        // 获取HttpSession和用户信息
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
            this.userId = null;
        } else {
            // 获取用户信息（增加空指针保护）
            if (userService != null) {
                User user = userService.getSafetyUser(userService.lambdaQuery()
                    .eq(User::getUserAccount, this.userAccount)
                    .one());
                if (user != null) {
                    this.username = user.getUsername();
                    this.userId = user.getId();
                } else {
                    this.username = this.userAccount;
                    this.userId = null;
                }
            } else {
                this.username = this.userAccount;
                this.userId = null;
            }
        }
        
        System.out.println("Enhanced WebSocket onOpen - User connecting: " + this.username + "(" + this.userAccount + ")");
        
        // 存储用户的会话和信息
        onlineUsers.put(this.userAccount, session);
        usernames.put(this.userAccount, this.username);
        if (this.userId != null) {
            userIds.put(this.userAccount, this.userId);
        }
        
        System.out.println("Current online users: " + usernames);
        
        // 只有登录用户才广播上线消息
        if (this.isLoggedIn) {
            // 检查并发送离线消息
            checkAndSendOfflineMessages();
            
            // 广播新用户加入
            String message = MessageUtils.getSystemMessage(this.username + " joined the chat");
            broadcastAllUsers(message);
            
            // 发送当前在线用户列表
            broadcastUserList();
        }
    }

    /**
     * 处理接收到的消息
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
            
            // 解析消息
            Map<String, Object> messageMap = JSON.parseObject(message);
            String messageType = (String) messageMap.get("type");
            
            if ("private".equals(messageType)) {
                // 处理私聊消息
                handlePrivateMessage(messageMap, session);
            } else {
                // 处理群聊消息（保持原有逻辑）
                handleGroupMessage(messageMap, session);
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
     * 处理私聊消息
     */
    private void handlePrivateMessage(Map<String, Object> messageMap, Session session) {
        String toUser = (String) messageMap.get("to");
        Object content = messageMap.get("content");
        
        if (toUser == null || content == null) {
            String errorMsg = MessageUtils.getSystemMessage("Invalid private message format");
            try {
                session.getBasicRemote().sendText(errorMsg);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        // 查找目标用户
        Session toSession = null;
        String toUserAccount = null;
        Long toUserId = null;
        
        for (Map.Entry<String, Session> entry : onlineUsers.entrySet()) {
            String username = usernames.get(entry.getKey());
            if (entry.getKey().equalsIgnoreCase(toUser) || 
                (username != null && username.equalsIgnoreCase(toUser))) {
                toSession = entry.getValue();
                toUserAccount = entry.getKey();
                toUserId = userIds.get(toUserAccount);
                break;
            }
        }

        if (toUserId == null) {
            // 如果目标用户不在线，尝试通过用户名查找用户ID
            User targetUser = (userService == null) ? null : userService.lambdaQuery()
                .eq(User::getUsername, toUser)
                .one();
            if (targetUser != null) {
                toUserId = targetUser.getId();
                // 同步补充账户标识，便于离线消息 key 使用
                toUserAccount = targetUser.getUserAccount();
            }
        }

        if (toUserId != null) {
            try {
                // 创建或获取聊天
                Chat chat = chatService.createOrGetChat(this.userId, toUserId);
                
                // 保存消息到数据库
                ChatMessage chatMessage = chatService.sendMessage(chat.getId(), this.userId, content.toString());
                
                // 格式化消息
                String formattedMessage = MessageUtils.getMessage(false, this.username, content);
                
                if (toSession != null && toSession.isOpen()) {
                    // 目标用户在线，直接发送
                    toSession.getBasicRemote().sendText(formattedMessage);
                    // 发送确认消息给发送者
                    session.getBasicRemote().sendText(formattedMessage);
                } else {
                    // 目标用户离线，存储离线消息
                    storeOfflineMessage(toUserAccount, formattedMessage);
                    String infoMsg = MessageUtils.getSystemMessage("Message saved and will be delivered to " + toUser + " when they come online");
                    session.getBasicRemote().sendText(infoMsg);
                }
            } catch (Exception e) {
                System.err.println("Error handling private message: " + e.getMessage());
                e.printStackTrace();
                String errorMsg = MessageUtils.getSystemMessage("Error sending private message: " + e.getMessage());
                try {
                    session.getBasicRemote().sendText(errorMsg);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        } else {
            String errorMsg = MessageUtils.getSystemMessage("User " + toUser + " not found");
            try {
                session.getBasicRemote().sendText(errorMsg);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 处理群聊消息
     */
    private void handleGroupMessage(Map<String, Object> messageMap, Session session) throws IOException {
        String toUser = (String) messageMap.get("to");
        Object content = messageMap.get("content");

        // 格式化消息
        String formattedMessage = MessageUtils.getMessage(false, this.username, content);

        if ("all".equals(toUser)) {
            // 广播给所有用户
            broadcastAllUsers(formattedMessage);
        } else {
            // 发送给特定用户（保持原有逻辑）
            Session toSession = null;
            String toUserAccount = null;
            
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
                if (!this.userAccount.equalsIgnoreCase(toUserAccount)) {
                    session.getBasicRemote().sendText(formattedMessage);
                }
            } else {
                storeOfflineMessage(toUser, formattedMessage);
                String infoMsg = MessageUtils.getSystemMessage("Message will be delivered to " + toUser + " when they come online");
                session.getBasicRemote().sendText(infoMsg);
            }
        }
    }

    /**
     * 检查并发送离线消息
     */
    private void checkAndSendOfflineMessages() {
        try {
            if (redisTemplate != null && this.userAccount != null) {
                String key = "offline_messages:" + this.userAccount;
                java.util.List<String> messages = redisTemplate.opsForList().range(key, 0, -1);
                if (messages != null && !messages.isEmpty()) {
                    System.out.println("Found " + messages.size() + " offline messages for " + this.userAccount);
                    for (String message : messages) {
                        Session currentSession = onlineUsers.get(this.userAccount);
                        if (currentSession != null && currentSession.isOpen()) {
                            currentSession.getBasicRemote().sendText(message);
                        }
                    }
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
     * 存储离线消息
     */
    private void storeOfflineMessage(String toUser, String message) {
        try {
            if (redisTemplate != null) {
                String key = "offline_messages:" + toUser;
                redisTemplate.opsForList().rightPush(key, message);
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
     * 处理WebSocket连接关闭
     */
    @OnClose
    public void onClose(Session session) {
        if (this.userAccount != null) {
            onlineUsers.remove(this.userAccount);
            usernames.remove(this.userAccount);
            userIds.remove(this.userAccount);
            System.out.println("User disconnected: " + this.username);
            System.out.println("Remaining online users: " + usernames);
            
            if (this.isLoggedIn) {
                String message = MessageUtils.getSystemMessage(this.username + " left the chat");
                broadcastAllUsers(message);
                broadcastUserList();
            }
        }
    }

    /**
     * 处理WebSocket错误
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
     * 广播消息给所有在线用户
     */
    private void broadcastAllUsers(String message) {
        System.out.println("Broadcasting message to all users: " + message);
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
     * 广播在线用户列表
     */
    private void broadcastUserList() {
        String userListMessage = MessageUtils.getSystemMessage("Online users: " + 
            onlineUsers.keySet().stream()
                .filter(user -> !user.startsWith("user_"))
                .map(usernames::get)
                .collect(java.util.stream.Collectors.joining(", ")));
        broadcastAllUsers(userListMessage);
    }

    /**
     * 获取当前在线用户列表
     */
    public static java.util.List<String> getOnlineUsers() {
        return new java.util.ArrayList<>(usernames.values());
    }

    /**
     * 获取当前在线用户账号列表
     */
    public static java.util.List<String> getOnlineUserAccounts() {
        return new java.util.ArrayList<>(onlineUsers.keySet());
    }
}

