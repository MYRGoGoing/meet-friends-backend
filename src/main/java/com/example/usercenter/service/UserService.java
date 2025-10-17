package com.example.usercenter.service;

import com.example.usercenter.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.usercenter.model.vo.UserVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

import static com.example.usercenter.constant.UserConstant.ADMIN_ROLE;
import static com.example.usercenter.constant.UserConstant.USER_LOGIN_STATE;

/**
 * @author MYR
 * @description 针对表【user】的数据库操作Service
 * @createDate 2025-03-25 08:58:42
 */
public interface UserService extends IService<User> {



    /**
     * 用户注释
     *
     * @param userAccount   用户账户
     * @param userPassword  用户密码
     * @param checkPassword 校验密码
     * @Param planetCode 星球编号
     * @return 用户 id
     */
    long userRegister(String userAccount, String userPassword, String checkPassword,String planetCode);

    /**
     * @param userAccount  用户账户
     * @param userPassword 用户密码
     * @param request
     *
     * @return 脱敏后的用户信息
     */
    User userLogin(String userAccount, String userPassword, HttpServletRequest request);

    /**
     * 用户脱敏
     * @param originUser
     * @return
     */
    User getSafetyUser(User originUser);

    /**
     * 请求用户注销
     * @param request
     * @return
     */
    int userLogout(HttpServletRequest request);

    /**
     * 根据标签搜索用户
     *
     * @param tagNameList
     * @return
     */
    List<User> searchUsersByTags(List<String> tagNameList);

    int updateUser(User user,User loginUser);

    /**
     * 获取当前登录用户信息
     * @return
     */
     User getLoginUser(HttpServletRequest request);

    /**
     * 是否为管理员
     *
     * @param request
     * @return
     */
    boolean isAdmin(HttpServletRequest request);

    /**
     *
     * @param loginUser
     * @return
     */
    boolean isAdmin(User loginUser);

    /**
     * 匹配用户
     * @param num
     * @param user
     * @return
     */
    List<User> matchUser(long num, User loginUser);
}
