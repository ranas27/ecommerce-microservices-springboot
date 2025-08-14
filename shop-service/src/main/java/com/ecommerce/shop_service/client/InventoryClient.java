package com.ecommerce.shop_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "inventory-service")
public interface InventoryClient {
    @GetMapping("/api/inventory/check-stock/{productId}")
    boolean checkStock(@PathVariable("productId") Long productId, @RequestParam("quantity") int quantity);

    @PostMapping("/api/inventory/deduct-stock/{productId}")
    void deductStock(@PathVariable("productId") Long productId, @RequestParam("quantity") int quantity);
}