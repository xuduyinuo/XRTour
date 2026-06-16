package com.xrtour;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.xrtour.mapper")
@EnableScheduling
public class XrTourApplication {
    public static void main(String[] args) {
        SpringApplication.run(XrTourApplication.class, args);
    }
}
