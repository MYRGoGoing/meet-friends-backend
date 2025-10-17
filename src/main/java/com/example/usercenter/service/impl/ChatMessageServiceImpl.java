package com.example.usercenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.usercenter.mapper.ChatMessageMapper;
import com.example.usercenter.model.entity.ChatMessage;
import com.example.usercenter.service.ChatMessageService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 聊天消息服务实现类
 */
@Service
public class ChatMessageServiceImpl extends ServiceImpl<ChatMessageMapper, ChatMessage> implements ChatMessageService {

    @Override
    public List<ChatMessage> getMessagesByChatId(Long chatId) {
        QueryWrapper<ChatMessage> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("chatId", chatId);
        queryWrapper.eq("isDelete", 0);
        queryWrapper.orderByAsc("sentAt");
        
        return this.list(queryWrapper);
    }

    @Override
    public void updateMessageReadStatus(Long messageId, Boolean isRead) {
        if (messageId == null) {
            return;
        }
        
        ChatMessage message = this.getById(messageId);
        if (message != null) {
            message.setIsRead(isRead);
            this.updateById(message);
        }
    }
}

