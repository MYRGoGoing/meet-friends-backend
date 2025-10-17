package com.example.usercenter.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.usercenter.model.entity.Chat;
import com.example.usercenter.model.entity.ChatMessage;

import java.util.List;

/**
 * 聊天服务接口
 */
public interface ChatService extends IService<Chat> {
    
    /**
     * 创建或获取聊天
     * @param user1Id 用户1 ID
     * @param user2Id 用户2 ID
     * @return 聊天对象
     */
    Chat createOrGetChat(Long user1Id, Long user2Id);
    
    /**
     * 发送消息
     * @param chatId 聊天ID
     * @param senderId 发送者ID
     * @param content 消息内容
     * @return 消息对象
     */
    ChatMessage sendMessage(Long chatId, Long senderId, String content);
    
    /**
     * 获取聊天历史
     * @param chatId 聊天ID
     * @return 消息列表
     */
    List<ChatMessage> getChatHistory(Long chatId);
    
    /**
     * 标记消息为已读
     * @param messages 消息列表
     * @return 已读消息列表
     */
    List<ChatMessage> markMessagesAsRead(List<ChatMessage> messages);
    
    /**
     * 获取用户的所有聊天列表
     * @param userId 用户ID
     * @return 聊天列表
     */
    List<Chat> getUserChats(Long userId);
}

