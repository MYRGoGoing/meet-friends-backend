package com.example.usercenter.controller;

import com.example.usercenter.common.BaseResponse;
import com.example.usercenter.common.ErrorCode;
import com.example.usercenter.common.ResultUtils;
import com.example.usercenter.exception.BusinessException;
import com.example.usercenter.model.entity.Chat;
import com.example.usercenter.model.entity.ChatMessage;
import com.example.usercenter.model.entity.User;
import com.example.usercenter.service.ChatService;
import com.example.usercenter.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天控制器
 */
@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = {"http://localhost:5173"})
@Slf4j
public class ChatController {

    @Resource
    private ChatService chatService;

    @Resource
    private UserService userService;

    /**
     * 创建或获取聊天
     * @param user2Id 对方用户ID
     * @param request HTTP请求
     * @return 聊天对象
     */
    @PostMapping
    public BaseResponse<Chat> createOrGetChat(
            @RequestParam Long user2Id,
            HttpServletRequest request) {
        if (user2Id == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }

        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }

        Chat chat = chatService.createOrGetChat(loginUser.getId(), user2Id);
        return ResultUtils.success(chat);
    }

    /**
     * 发送消息
     * @param chatId 聊天ID
     * @param content 消息内容
     * @param request HTTP请求
     * @return 消息对象
     */
    @PostMapping("/{chatId}/messages")
    public BaseResponse<ChatMessage> sendMessage(
            @PathVariable Long chatId,
            @RequestBody String content,
            HttpServletRequest request) {
        if (chatId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "聊天ID不能为空");
        }
        if (StringUtils.isBlank(content)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "消息内容不能为空");
        }

        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }

        ChatMessage message = chatService.sendMessage(chatId, loginUser.getId(), content);
        return ResultUtils.success(message);
    }

    /**
     * 获取聊天历史
     * @param chatId 聊天ID
     * @param request HTTP请求
     * @return 消息列表
     */
    @GetMapping("/{chatId}/messages")
    public BaseResponse<List<ChatMessage>> getChatHistory(
            @PathVariable Long chatId,
            HttpServletRequest request) {
        if (chatId == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "聊天ID不能为空");
        }

        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }

        // 验证用户是否有权限查看此聊天
        Chat chat = chatService.getById(chatId);
        if (chat == null || chat.getIsDelete() == 1) {
            throw new BusinessException(ErrorCode.NULL_ERROR, "聊天不存在");
        }
        if (!chat.getUser1Id().equals(loginUser.getId()) && !chat.getUser2Id().equals(loginUser.getId())) {
            throw new BusinessException(ErrorCode.NO_AUTH, "无权限查看此聊天");
        }

        List<ChatMessage> messages = chatService.getChatHistory(chatId);
        // 标记消息为已读
        chatService.markMessagesAsRead(messages);
        return ResultUtils.success(messages);
    }

    /**
     * 获取用户的所有聊天列表
     * @param request HTTP请求
     * @return 聊天列表
     */
    @GetMapping("/list")
    public BaseResponse<List<Chat>> getUserChats(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN);
        }

        List<Chat> chats = chatService.getUserChats(loginUser.getId());
        return ResultUtils.success(chats);
    }
}

