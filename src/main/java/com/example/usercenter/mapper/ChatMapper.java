package com.example.usercenter.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.usercenter.model.entity.Chat;
import org.apache.ibatis.annotations.Mapper;

/**
 * 聊天Mapper接口
 */
@Mapper
public interface ChatMapper extends BaseMapper<Chat> {
}

