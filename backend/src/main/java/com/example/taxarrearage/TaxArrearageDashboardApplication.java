package com.example.taxarrearage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TaxArrearageDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaxArrearageDashboardApplication.class, args);
    }
}
