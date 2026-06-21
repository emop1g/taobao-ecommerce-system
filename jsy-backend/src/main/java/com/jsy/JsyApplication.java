package com.jsy;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.jsy.mapper")
public class JsyApplication {
    public static void main(String[] args) {
        SpringApplication.run(JsyApplication.class, args);
        System.out.println("淘宝宝后端启动成功！API文档: http://localhost:8080/doc.html");
    }
}
