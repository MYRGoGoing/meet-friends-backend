package com.example.usercenter.model.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.example.usercenter.common.PageRequest;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 队伍查询封装类
 */
@Data
public class TeamQuery extends PageRequest {
    /**
     *
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * id 列表
     */
    private List<Long> idList;

    /**
     * 队伍名称
     */
    private String name;

    /**
     * 搜索关键词 同时对队伍名称和描述进行搜索
     *
     */
    private String searchText;

    /**
     * 描述
     */
    private String description;

    /**
     * 队伍最大人数
     */
    private Integer maxNum;


    /**
     * 用户id
     */
    private Long userId;

    /**
     * (0-公开，1-私有，2-加密)
     */
    private Integer status;


}
