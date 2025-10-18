package com.example.taskmenu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.taskmenu")
public class TaskMenuApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskMenuApplication.class, args);
    }

}
