package com.eventstorming.modeling;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ModelingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ModelingApplication.class, args);
    }
}
