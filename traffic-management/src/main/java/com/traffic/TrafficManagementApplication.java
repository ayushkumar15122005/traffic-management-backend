package com.traffic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.logging.Logger;

@SpringBootApplication
@EnableScheduling
public class TrafficManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(TrafficManagementApplication.class, args);
        Logger.getLogger("TrafficManagement")
              .info("Traffic Management System started on http://localhost:8080");
    }
}
