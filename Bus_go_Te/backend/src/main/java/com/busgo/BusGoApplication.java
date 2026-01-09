package com.busgo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * BusGo Application - Main Entry Point
 *
 * Bus ticket booking platform backend application
 *
 * @author BusGo Team
 * @version 1.0.0
 * @since 2024-01-09
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class BusGoApplication {

    public static void main(String[] args) {
        SpringApplication.run(BusGoApplication.class, args);
    }

}
