package com.example.usercenter.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.usercenter.model.entity.ChatMessage;

/**
 * 聊天消息服务接口
 */
public interface ChatMessageService extends IService<ChatMessage> {
    
    /**
     * 根据聊天ID获取消息列表
     * @param chatId 聊天ID
     * @return 消息列表
     */
    java.util.List<ChatMessage> getMessagesByChatId(Long chatId);
    
    /**
     * 标记消息为已读
     * @param messageId 消息ID
     * @param isRead 是否已读
     */
    void updateMessageReadStatus(Long messageId, Boolean isRead);
}

