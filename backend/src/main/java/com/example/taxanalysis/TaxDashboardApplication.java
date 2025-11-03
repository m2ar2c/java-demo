package com.example.taxanalysis;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan(basePackages = "com.example.taxanalysis.mapper")
public class TaxDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaxDashboardApplication.class, args);
    }
}
