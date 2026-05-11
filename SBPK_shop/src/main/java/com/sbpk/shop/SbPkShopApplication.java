package com.sbpk.shop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.sbpk.shop.mapper")
public class SbPkShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(SbPkShopApplication.class, args);
    }
}
