package com.example.usercenter.model.entity.request;


import lombok.Data;

import java.io.Serializable;

/**
 * 用户退出队伍
 */
@Data
public class TeamQuitRequest implements Serializable {
    /**
     * 队伍ID
     */
    private Long teamId;

}
