package com.ecommerce.inventory_service.controller;

import com.ecommerce.inventory_service.model.Product;
import com.ecommerce.inventory_service.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    @Autowired
    private InventoryService inventoryService;

    @PostMapping("/products")
    public Product createProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal price,
            @RequestParam int quantity) {
        return inventoryService.createProduct(name, description, price, quantity);
    }

    @PutMapping("/products/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestParam int quantity) {
        return inventoryService.updateProduct(id, quantity);
    }

    @GetMapping("/check-stock/{productId}")
    public boolean checkStock(@PathVariable Long productId, @RequestParam int quantity) {
        return inventoryService.isInStock(productId, quantity);
    }

    @PostMapping("/deduct-stock/{productId}")
    public void deductStock(@PathVariable Long productId, @RequestParam int quantity) {
        inventoryService.deductStock(productId, quantity);
    }
}