package com.taskqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point of the application.
 *
 * @EnableScheduling - enables the background worker to run on a schedule
 * @SpringBootApplication - tells Spring Boot this is the main class
 */
@SpringBootApplication
@EnableScheduling
public class TaskQueueApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskQueueApplication.class, args);
        System.out.println("==============================================");
        System.out.println("  Task Queue System is running!");
        System.out.println("  API: http://localhost:8080/api/tasks");
        System.out.println("  H2 Console: http://localhost:8080/h2-console");
        System.out.println("==============================================");
    }
}
