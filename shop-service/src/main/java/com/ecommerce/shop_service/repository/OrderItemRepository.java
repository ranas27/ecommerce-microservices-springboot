package com.ecommerce.shop_service.repository;

import com.ecommerce.shop_service.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}