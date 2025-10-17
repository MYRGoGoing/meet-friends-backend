package com.example.usercenter.service;

import com.example.usercenter.model.dto.TeamQuery;
import com.example.usercenter.model.entity.Team;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.usercenter.model.entity.User;
import com.example.usercenter.model.entity.request.TeamJoinRequest;
import com.example.usercenter.model.entity.request.TeamQuitRequest;
import com.example.usercenter.model.entity.request.TeamUpdateRequest;
import com.example.usercenter.model.vo.TeamUserVo;

import java.util.List;

/**
* @author MYR
* @description 针对表【team】的数据库操作Service
* @createDate 2025-06-03 20:04:38
*/
public interface TeamService extends IService<Team> {
    /**
     * 创建用户
     * @param team
     * @param loginUser
     * @return
     */
    long addTeam(Team team, User loginUser);

    /**
     * 搜索队伍
     * @param teamQuery
     * @return
     */
    List<TeamUserVo> listTeams(TeamQuery teamQuery,boolean isAdmin);

    /**
     * 更新队伍
     * @param teamUpdateRequest
     * @return
     */

    boolean updateTeam(TeamUpdateRequest teamUpdateRequest, User loginUser);

    /**
     * 加入队伍
     * @param teamJoinRequest
     * @return
     */
    boolean joinTeam(TeamJoinRequest teamJoinRequest,User loginUser);

    /**
     * 退出队伍
     * @param teamQuitRequest
     * @param loginUser
     * @return
     */
    boolean quitTeam(TeamQuitRequest teamQuitRequest, User loginUser);

    /**
     *
     * 解散队伍
     * @param id
     * @return
     */
    boolean deleteTeam(long id,User loginUser);
}
