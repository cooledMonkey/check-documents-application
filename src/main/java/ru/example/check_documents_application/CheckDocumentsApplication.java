package ru.example.check_documents_application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CheckDocumentsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CheckDocumentsApplication.class, args);
    }

}
