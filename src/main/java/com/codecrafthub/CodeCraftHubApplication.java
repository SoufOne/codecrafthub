package com.codecrafthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The starting point of the application.
 *
 * @SpringBootApplication tells Spring to scan this package and its sub-packages
 * for classes such as our controller and service, and to create them for us.
 */
@SpringBootApplication
public class CodeCraftHubApplication {

    public static void main(String[] args) {
        // Starts Spring and the embedded web server.
        SpringApplication.run(CodeCraftHubApplication.class, args);
    }
}
