package com.ecommerce.shop_service.repository;

import com.ecommerce.shop_service.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {
}