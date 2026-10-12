package org.test.esdp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.test.esdp.service.EmailService;

@SpringBootApplication
public class EsdpApplication {

    public static void main(String[] args) {
        SpringApplication.run(EsdpApplication.class, args);
    }

//    @Bean
//    public CommandLineRunner testMail(EmailService emailService) {
//        return args -> {
//            emailService.send("student@test.com", "Тест почты", "Привет! Это тестовое письмо из Brain Ecology.");
//        };
//    }

}
