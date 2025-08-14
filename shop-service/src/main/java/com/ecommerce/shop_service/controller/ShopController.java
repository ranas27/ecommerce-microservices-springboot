package com.ecommerce.shop_service.controller;

import com.ecommerce.shop_service.model.Product;
import com.ecommerce.shop_service.model.Cart;
import com.ecommerce.shop_service.model.Order;
import com.ecommerce.shop_service.service.ShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/shop")
public class ShopController {
    @Autowired
    private ShopService shopService;

    @PostMapping("/products")
    public Product createProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal price,
            @RequestParam int quantity) {
        return shopService.createProduct(name, description, price, quantity);
    }

    @PostMapping("/cart")
    public Cart createCart() {
        return shopService.createCart();
    }

    @PostMapping("/cart/add")
    public void addToCart(
            @RequestParam Long cartId,
            @RequestParam Long productId,
            @RequestParam int quantity) {
        shopService.addToCart(cartId, productId, quantity);
    }

    @PostMapping("/orders")
    public Order createOrder(
            @RequestParam Long cartId,
            @RequestParam String userEmail) {
        return shopService.createOrder(cartId, userEmail);
    }
}