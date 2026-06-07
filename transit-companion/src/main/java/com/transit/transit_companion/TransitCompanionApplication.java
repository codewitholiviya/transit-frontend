package com.transit.transit_companion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TransitCompanionApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                TransitCompanionApplication.class,
                args
        );
    }
}