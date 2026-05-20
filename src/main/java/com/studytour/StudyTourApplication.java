package com.studytour;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class StudyTourApplication {
    public static void main(String[] args) {
        SpringApplication.run(StudyTourApplication.class, args);
    }
}
