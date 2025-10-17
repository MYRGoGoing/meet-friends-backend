package com.example.usercenter.model.vo;

import com.baomidou.mybatisplus.annotation.*;
import com.example.usercenter.model.entity.User;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
public class TeamUserVo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 队伍名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 队伍最大人数
     */
    private Integer maxNum;

    /**
     * 创建时间
     */
    private Date expireTime;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * (0-公开，1-私有，2-加密)
     */
    private Integer status;


    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 船舰人用户列表
     */
    UserVo createUser;

    /**
     * 已加入的用户数量
     */
   private Integer hasJoinNum;

    /**
     * 是否已经加入队伍
     */
   private boolean hasJoin = false;

}
