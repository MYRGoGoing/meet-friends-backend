package com.example.usercenter.model.entity.request;


import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class TeamJoinRequest implements Serializable {
    /**
     * 队伍ID
     */
    private Long teamId;
    /**
     * 密码
     */
    private String password;

}
