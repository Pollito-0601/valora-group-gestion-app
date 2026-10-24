package com.valoragroup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GestionApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(GestionApiApplication.class, args);
    }
}
