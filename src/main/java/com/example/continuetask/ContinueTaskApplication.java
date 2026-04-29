package com.example.continuetask;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.mybatis.spring.annotation.MapperScan;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
@MapperScan("com.example.continuetask.persistence.mapper")
public class ContinueTaskApplication {
    public static void main(String[] args) {
        SpringApplication.run(ContinueTaskApplication.class, args);
    }
}

