package com.agendix;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "com.agendix.config",
        "com.agendix.controller",
        "com.agendix.exception",
        "com.agendix.mapper",
        "com.agendix.security",
        "com.agendix.service"
})
public class AgendixApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgendixApplication.class, args);
    }
}
