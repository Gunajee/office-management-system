package com.office.management;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class OfficeManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(OfficeManagementSystemApplication.class, args);
    }
}
