package com.yhd.order_taking_system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@MapperScan("com.yhd.order_taking_system.mapper")
@EnableScheduling
@SpringBootApplication
public class OrderTakingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderTakingSystemApplication.class, args);
    }

}
