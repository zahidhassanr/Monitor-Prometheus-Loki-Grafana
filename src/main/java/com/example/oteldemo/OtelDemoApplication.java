package com.example.oteldemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OtelDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OtelDemoApplication.class, args);
    }
}
