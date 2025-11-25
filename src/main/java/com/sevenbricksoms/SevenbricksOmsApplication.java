package com.sevenbricksoms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SevenbricksOmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(SevenbricksOmsApplication.class, args);
    }

}
