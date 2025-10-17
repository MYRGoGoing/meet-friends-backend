package com.example.usercenter.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天实体类
 * @TableName chat
 */
@TableName(value = "chat")
@Data
public class Chat implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 聊天ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户1 ID
     */
    private Long user1Id;

    /**
     * 用户2 ID
     */
    private Long user2Id;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDelete;

    /**
     * 聊天消息列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<ChatMessage> messages;
}

