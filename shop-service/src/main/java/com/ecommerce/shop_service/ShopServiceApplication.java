package com.ecommerce.shop_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory;

@SpringBootApplication

@EnableFeignClients
public class ShopServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(ShopServiceApplication.class, args);
	}
}