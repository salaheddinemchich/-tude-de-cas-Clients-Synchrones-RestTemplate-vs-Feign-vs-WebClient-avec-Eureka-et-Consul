package com.lab.clientservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@RestController
public class ClientController {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CarFeignClient carFeignClient;

    @Autowired
    private WebClient.Builder webClientBuilder;

    private static final String SERVICE_URL = "http://service-voiture/api/cars/byClient/";

    @GetMapping("/api/clients/{id}/car/rest")
    public Car getCarRest(@PathVariable Long id) {
        return restTemplate.getForObject(SERVICE_URL + id, Car.class);
    }

    @GetMapping("/api/clients/{id}/car/feign")
    public Car getCarFeign(@PathVariable Long id) {
        return carFeignClient.getCarByClient(id);
    }

    @GetMapping("/api/clients/{id}/car/webclient")
    public Car getCarWebClient(@PathVariable Long id) {
        return webClientBuilder.build()
                .get()
                .uri(SERVICE_URL + id)
                .retrieve()
                .bodyToMono(Car.class)
                .block(); // Blocking for comparison
    }
}
