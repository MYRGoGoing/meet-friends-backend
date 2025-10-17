package com.example.usercenter.once;


import com.example.usercenter.mapper.UserMapper;
import com.example.usercenter.model.entity.User;
import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

@Component
public class InsertUsers {
    @Resource
    private UserMapper userMapper;

    /**
     * 批量插入用户
     */
 //   @Scheduled(initialDelay = 5000,fixedRate = Long.MAX_VALUE)
    public void doInsertUsers(){
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        final int INSERT_NUM = 1000;
        for(int i = 0; i<INSERT_NUM;i++){
            User user = new User();
            user.setUsername("假鱼皮");
            user.setUserAccount("fakeyupi");
            user.setAvatarUrl("http://tiebapic.baidu.com/forum/w%3D580/sign=9627118a4c7b02080cc93fe952d9f25f/a4d09b13b07eca809d1900c8d72397dda04483c6.jpg?tbpicau=2025-06-07-05_f08a689914e7812b8b65aec5368cf6e5");
            user.setGender(0);
            user.setUserPassword("12345678");
            user.setPhone("123");
            user.setEmail("123@qq.com");
            user.setUserStatus(0);
            user.setUserRole(0);
            user.setPlanetCode("11111");
            user.setTags("[]");

            userMapper.insert(user);
        }
        stopWatch.stop();
        System.out.println(stopWatch.getTotalTimeMillis());

    }

    public static void main(String[] args) {
        new InsertUsers().doInsertUsers();
    }
}
