package com.parking.smartlot;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@OpenAPIDefinition(
    info = @Info(
        title = "Smart Parking Lot Backend API",
        version = "1.0.0",
        description = "Backend system for smart parking lot management"
    )
)
public class SmartParkingLotApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartParkingLotApplication.class, args);
    }
}
