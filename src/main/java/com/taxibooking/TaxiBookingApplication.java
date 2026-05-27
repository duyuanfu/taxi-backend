package com.taxibooking;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.taxibooking.mapper")
public class TaxiBookingApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaxiBookingApplication.class, args);
    }
}
