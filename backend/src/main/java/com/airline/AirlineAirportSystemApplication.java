package com.airline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main application entry point for the Airline Reservation & Airport Management System (ARAMS).
 * Configures asynchronous operations, task scheduling, and caching.
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableCaching
@ConfigurationPropertiesScan
public class AirlineAirportSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(AirlineAirportSystemApplication.class, args);
    }
}
