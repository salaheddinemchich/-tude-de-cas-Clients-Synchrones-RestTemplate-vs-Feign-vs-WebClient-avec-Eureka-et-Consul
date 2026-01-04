package com.lab.carservice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
public class CarController {

    private static final Logger log = LoggerFactory.getLogger(CarController.class);

    @GetMapping("/api/cars/byClient/{clientId}")
    public Car getCarByClient(@PathVariable Long clientId) {
        log.info("Request received for client {}", clientId);
        
        // Simulating delay for performance testing
        try {
            Thread.sleep(50); // 50ms delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Mock response
        return new Car(10L, "Toyota", "Yaris", clientId);
    }
}
