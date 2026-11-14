package com.worksphere;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * WorkSphere — Enterprise Project & Team Management System.
 *
 * <p>This is the entry point of the Spring Boot application.
 * {@code @SpringBootApplication} is a convenience annotation that combines:
 * <ul>
 *   <li>{@code @Configuration}   — marks this class as a source of bean definitions</li>
 *   <li>{@code @EnableAutoConfiguration} — tells Spring Boot to configure beans automatically</li>
 *   <li>{@code @ComponentScan}   — scans the {@code com.worksphere} package for components</li>
 * </ul>
 */
@SpringBootApplication
public class WorkSphereApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkSphereApplication.class, args);
    }
}
