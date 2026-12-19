package com.taguig.pup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@MapperScan("com.taguig.pup.mapper")
public class MyBlogApplication {

    public static void main(final String[] args) {
        SpringApplication.run(MyBlogApplication.class, args);
    }
}
