package com.example.usercenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.usercenter.exception.BusinessException;
import com.example.usercenter.mapper.ChatMapper;
import com.example.usercenter.model.entity.Chat;
import com.example.usercenter.model.entity.ChatMessage;
import com.example.usercenter.service.ChatMessageService;
import com.example.usercenter.service.ChatService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天服务实现类
 */
@Service
public class ChatServiceImpl extends ServiceImpl<ChatMapper, Chat> implements ChatService {

    @Resource
    private ChatMessageService chatMessageService;

    @Override
    @Transactional
    public Chat createOrGetChat(Long user1Id, Long user2Id) {
        if (user1Id == null || user2Id == null) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }
        
        if (user1Id.equals(user2Id)) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.PARAMS_ERROR, "不能与自己聊天");
        }

        // 查找已存在的聊天（双向查找）
        QueryWrapper<Chat> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper
                .eq("user1Id", user1Id).eq("user2Id", user2Id)
                .or()
                .eq("user1Id", user2Id).eq("user2Id", user1Id)
        );
        queryWrapper.eq("isDelete", 0);
        
        Chat existingChat = this.getOne(queryWrapper);
        if (existingChat != null) {
            return existingChat;
        }

        // 创建新聊天
        Chat chat = new Chat();
        chat.setUser1Id(user1Id);
        chat.setUser2Id(user2Id);
        chat.setCreateTime(LocalDateTime.now());
        chat.setUpdateTime(LocalDateTime.now());
        chat.setIsDelete(0);
        
        this.save(chat);
        return chat;
    }

    @Override
    @Transactional
    public ChatMessage sendMessage(Long chatId, Long senderId, String content) {
        if (chatId == null || senderId == null || content == null || content.trim().isEmpty()) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.PARAMS_ERROR, "参数不能为空");
        }

        // 验证聊天是否存在
        Chat chat = this.getById(chatId);
        if (chat == null || chat.getIsDelete() == 1) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.NULL_ERROR, "聊天不存在");
        }

        // 验证发送者是否为聊天参与者
        if (!chat.getUser1Id().equals(senderId) && !chat.getUser2Id().equals(senderId)) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.NO_AUTH, "无权限发送消息");
        }

        // 创建消息
        ChatMessage message = new ChatMessage();
        message.setChatId(chatId);
        message.setSenderId(senderId);
        message.setContent(content.trim());
        message.setSentAt(LocalDateTime.now());
        message.setIsRead(false);
        message.setCreateTime(LocalDateTime.now());
        message.setUpdateTime(LocalDateTime.now());
        message.setIsDelete(0);

        chatMessageService.save(message);
        return message;
    }

    @Override
    public List<ChatMessage> getChatHistory(Long chatId) {
        if (chatId == null) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.PARAMS_ERROR, "聊天ID不能为空");
        }

        // 验证聊天是否存在
        Chat chat = this.getById(chatId);
        if (chat == null || chat.getIsDelete() == 1) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.NULL_ERROR, "聊天不存在");
        }

        return chatMessageService.getMessagesByChatId(chatId);
    }

    @Override
    @Transactional
    public List<ChatMessage> markMessagesAsRead(List<ChatMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return messages;
        }

        for (ChatMessage message : messages) {
            if (!message.getIsRead()) {
                message.setIsRead(true);
                message.setUpdateTime(LocalDateTime.now());
                chatMessageService.updateById(message);
            }
        }
        return messages;
    }

    @Override
    public List<Chat> getUserChats(Long userId) {
        if (userId == null) {
            throw new BusinessException(com.example.usercenter.common.ErrorCode.PARAMS_ERROR, "用户ID不能为空");
        }

        QueryWrapper<Chat> queryWrapper = new QueryWrapper<>();
        queryWrapper.and(wrapper -> wrapper
                .eq("user1Id", userId)
                .or()
                .eq("user2Id", userId)
        );
        queryWrapper.eq("isDelete", 0);
        queryWrapper.orderByDesc("updateTime");

        return this.list(queryWrapper);
    }
}

