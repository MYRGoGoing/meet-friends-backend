package com.example.usercenter.ws;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.example.usercenter.common.BaseResponse;
import com.example.usercenter.model.entity.User;
import com.example.usercenter.model.entity.request.UserLoginRequest;
import com.example.usercenter.service.UserService;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WebSocketChatTest {

    @LocalServerPort
    private int port;

    @Autowired
    private UserService userService;

    private RestTemplate restTemplate;
    private String baseUrl;
    private TestWebSocketClient client1;
    private TestWebSocketClient client2;
    private String sessionId1;
    private String sessionId2;

    @BeforeEach
    void setup() throws Exception {
        restTemplate = new RestTemplateBuilder()
            .defaultHeader("Content-Type", "application/json")
            .defaultHeader("Accept", "application/json")
            .build();
        baseUrl = "http://localhost:" + port;
        System.out.println("Using base URL: " + baseUrl);

        // 登录用户
        System.out.println("开始测试用户登录...");
        sessionId1 = loginUser("Dogyupi", "12345678");
        System.out.println("用户1登录结果 sessionId: " + sessionId1);
        if (sessionId1 == null) {
            throw new RuntimeException("用户1登录失败");
        }

        sessionId2 = loginUser("Dogyupi2", "12345678");
        System.out.println("用户2登录结果 sessionId: " + sessionId2);
        if (sessionId2 == null) {
            throw new RuntimeException("用户2登录失败");
        }

        // 建立WebSocket连接
        String wsUrl = "ws://localhost:" + port + "/chat";
        System.out.println("尝试连接WebSocket: " + wsUrl);
        
        client1 = new TestWebSocketClient(new URI(wsUrl));
        client2 = new TestWebSocketClient(new URI(wsUrl));

        // 添加cookie并连接
        client1.addHeader("Cookie", "SESSION=" + sessionId1);
        client2.addHeader("Cookie", "SESSION=" + sessionId2);

        boolean connected1 = client1.connectBlocking(5, TimeUnit.SECONDS);
        System.out.println("客户端1连接状态: " + connected1);
        
        boolean connected2 = client2.connectBlocking(5, TimeUnit.SECONDS);
        System.out.println("客户端2连接状态: " + connected2);

        if (!connected1 || !connected2) {
            throw new RuntimeException("WebSocket连接失败");
        }

        // 等待连接完全建立
        Thread.sleep(1000);
    }

    @Test
    @Order(1)
    @DisplayName("测试群发消息")
    void testBroadcastMessage() throws Exception {
        // 准备测试消息
        JSONObject message = new JSONObject();
        message.put("type", "chat");
        message.put("toUser", "all");
        message.put("message", "大家好！");
        
        String messageStr = message.toString();
        System.out.println("发送消息: " + messageStr);

        // 发送消息
        client1.send(messageStr);

        // 等待一下确保消息发送完成
        Thread.sleep(1000);

        // 验证client2是否收到消息
        String receivedMessage = client2.getNextMessage(10);  // 增加超时时间到10秒
        System.out.println("接收到的消息: " + receivedMessage);
        
        assertNotNull(receivedMessage, "未收到广播消息");

        JSONObject received = JSON.parseObject(receivedMessage);
        assertEquals("大家好！", received.getString("message"), "消息内容不匹配");
    }

    @Test
    @Order(2)
    @DisplayName("测试私聊消息")
    void testPrivateMessage() throws Exception {
        // 准备私聊消息
        JSONObject message = new JSONObject();
        message.put("type", "chat");
        message.put("toUser", "Dogyupi2");  // 使用实际的用户名
        message.put("message", "这是私聊消息");
        
        String messageStr = message.toString();
        System.out.println("发送消息: " + messageStr);

        // 发送消息
        client1.send(messageStr);

        // 等待一下确保消息发送完成
        Thread.sleep(1000);

        // 验证client2是否收到消息
        String receivedMessage = client2.getNextMessage(10);  // 增加超时时间到10秒
        System.out.println("接收到的消息: " + receivedMessage);
        
        assertNotNull(receivedMessage, "未收到私聊消息");

        JSONObject received = JSON.parseObject(receivedMessage);
        assertEquals("这是私聊消息", received.getString("message"), "消息内容不匹配");
    }

    @AfterEach
    void cleanup() throws Exception {
        if (client1 != null && client1.isOpen()) {
            client1.closeBlocking();
        }
        if (client2 != null && client2.isOpen()) {
            client2.closeBlocking();
        }
    }

    // 辅助方法：用户登录
    private String loginUser(String userAccount, String password) {
        UserLoginRequest loginRequest = new UserLoginRequest();
        loginRequest.setUserAccount(userAccount);
        loginRequest.setUserPassword(password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Origin", "http://localhost:" + port);

        HttpEntity<UserLoginRequest> request = new HttpEntity<>(loginRequest, headers);
        
        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    baseUrl + "/user/login",
                    HttpMethod.POST,
                    request,
                    String.class
            );

            System.out.println("登录响应状态: " + response.getStatusCode());
            System.out.println("登录响应体: " + response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // 从响应头中获取SESSION
                List<String> cookies = response.getHeaders().get("Set-Cookie");
                if (cookies != null) {
                    for (String cookie : cookies) {
                        if (cookie.startsWith("SESSION=")) {
                            String sessionId = cookie.split(";")[0].substring("SESSION=".length());
                            System.out.println("获取到的sessionId: " + sessionId);
                            return sessionId;
                        }
                    }
                }
                System.out.println("登录成功但未获取到sessionId，响应头: " + response.getHeaders());
            } else {
                System.out.println("登录失败: " + response.getStatusCode());
            }
        } catch (Exception e) {
            System.out.println("登录异常: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // 测试用WebSocket客户端
    private static class TestWebSocketClient extends WebSocketClient {
        private final List<CompletableFuture<String>> messageFutures = new ArrayList<>();
        private final List<String> receivedMessages = new ArrayList<>();

        public TestWebSocketClient(URI serverUri) {
            super(serverUri);
        }

        @Override
        public void onOpen(ServerHandshake handshakedata) {
            System.out.println("WebSocket连接已建立");
        }

        @Override
        public void onMessage(String message) {
            System.out.println("收到消息: " + message);
            synchronized (receivedMessages) {
                receivedMessages.add(message);
                CompletableFuture<String> future = messageFutures.isEmpty() ? null : messageFutures.remove(0);
                if (future != null) {
                    future.complete(message);
                }
            }
        }

        @Override
        public void onClose(int code, String reason, boolean remote) {
            System.out.println("WebSocket连接已关闭: " + reason);
        }

        @Override
        public void onError(Exception ex) {
            System.err.println("WebSocket错误: " + ex.getMessage());
            ex.printStackTrace();
            synchronized (receivedMessages) {
                for (CompletableFuture<String> future : messageFutures) {
                    future.completeExceptionally(ex);
                }
                messageFutures.clear();
            }
        }

        public String getNextMessage(int timeoutSeconds) throws Exception {
            synchronized (receivedMessages) {
                if (!receivedMessages.isEmpty()) {
                    return receivedMessages.remove(0);
                }
                CompletableFuture<String> future = new CompletableFuture<>();
                messageFutures.add(future);
                return future.get(timeoutSeconds, TimeUnit.SECONDS);
            }
        }
    }
} 