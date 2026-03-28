package com.xiaoyuanchaoshi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.xiaoyuanchaoshi.mapper")
public class XiaoyuanchaoshiApplication {

    public static void main(String[] args) {
        SpringApplication.run(XiaoyuanchaoshiApplication.class, args);
    }

}
