package com.yhd.order_taking_system.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Time;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Configuration
public class ThreadPoolConfig {
   @Bean
   public ThreadPoolExecutor threadPoolExecutor(){
       return  new ThreadPoolExecutor(
                   5,
                   10,
                   1000,
                   TimeUnit.MILLISECONDS,
                   new ArrayBlockingQueue<>(100),
                   new ThreadPoolExecutor.AbortPolicy()
           );
   }
}

