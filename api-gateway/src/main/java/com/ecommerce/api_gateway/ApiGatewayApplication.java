package com.ecommerce.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {
	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

	@Bean
	public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
		return builder.routes()
				.route("wallet", r -> r.path("/api/wallet/**")
						.uri("lb://wallet-service"))
				.route("shop", r -> r.path("/api/shop/**")
						.uri("lb://shop-service"))
				.route("inventory", r -> r.path("/api/inventory/**")
						.uri("lb://inventory-service"))
				.build();
	}
}