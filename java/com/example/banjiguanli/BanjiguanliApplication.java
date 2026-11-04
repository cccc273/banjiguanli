package com.example.banjiguanli;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.banjiguanli.mapper")
public class BanjiguanliApplication {

    public static void main(String[] args) {
        SpringApplication.run(BanjiguanliApplication.class, args);
    }
}
