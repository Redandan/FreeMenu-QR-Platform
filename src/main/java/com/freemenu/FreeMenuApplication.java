package com.freemenu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class FreeMenuApplication {
    public static void main(String[] args) {
        SpringApplication.run(FreeMenuApplication.class, args);
    }
}
