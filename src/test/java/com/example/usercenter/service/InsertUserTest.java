package com.example.usercenter.service;

import com.example.usercenter.mapper.UserMapper;
import com.example.usercenter.model.entity.User;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static net.sf.jsqlparser.util.validation.metadata.NamedObject.user;

@SpringBootTest
public class InsertUserTest {
    @Resource
    private UserService userService;

    //cpu 密集型:分配核心线程数 cpu - 1
    //io 密集型 ：网络传输  操作数据库  分配的核心线程数多一点 可以大于 CPU核数
    private ExecutorService executorService = new ThreadPoolExecutor(60,1000,10000, TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(100000));
    //自己定义的线程
    //线程切换需要时间 并且 性能有关
    @Test
    public void doInsertUsers(){
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        final int INSERT_NUM = 100000;
        List<User> userList = new ArrayList<User>();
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
            userList.add(user);
        }
        userService.saveBatch(userList,1000);
        stopWatch.stop();
        System.out.println(stopWatch.getTotalTimeMillis());



    }
    @Test
    public void doConcurrencyInsertUsers(){
        StopWatch stopWatch1 = new StopWatch();
        stopWatch1.start();
        int batchSize = 5000;
        int j = 0;
        List<CompletableFuture<Void>> futureList = new ArrayList<>();

        for(int i = 0; i<20;i++){
            List<User> userList = new ArrayList<User>();
           while(true){
               j++;
               User user = new User();
               user.setUsername("myr");
               user.setUserAccount("123");
               user.setAvatarUrl("http://tiebapic.baidu.com/forum/w%3D580/sign=9627118a4c7b02080cc93fe952d9f25f/a4d09b13b07eca809d1900c8d72397dda04483c6.jpg?tbpicau=2025-06-07-05_f08a689914e7812b8b65aec5368cf6e5");
               user.setGender(0);
               user.setUserPassword("12345678");
               user.setPhone("123");
               user.setEmail("123@qq.com");
               user.setUserStatus(0);
               user.setUserRole(0);
               user.setPlanetCode("11111");
               user.setTags("[]");
               userList.add(user);
               if(j%batchSize==0){
                   break;
               }
           }
           CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
            userService.saveBatch(userList,batchSize);
        },executorService);
         futureList.add(future);
        }
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();
        stopWatch1.stop();
        System.out.println(stopWatch1.getTotalTimeMillis());



    }
}
