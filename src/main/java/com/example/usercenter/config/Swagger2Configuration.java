package com.example.usercenter.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"dev","test"})
public class Swagger2Configuration {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("用户中心接口文档")
                        .description("用户中心接口文档")
                        .version("1.0")
                        .contact(new Contact()
                                .name("鱼皮用户中心")
                                .url("https://www.itbaima.cn/")
                                .email("xx@qq.com")));
        //访问地址是 localhost:8080/doc.html
    }
}