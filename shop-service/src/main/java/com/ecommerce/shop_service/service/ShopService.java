package com.ecommerce.shop_service.service;

import com.ecommerce.shop_service.model.Product;
import com.ecommerce.shop_service.model.Cart;
import com.ecommerce.shop_service.model.CartItem;
import com.ecommerce.shop_service.model.Order;
import com.ecommerce.shop_service.model.OrderItem;
import com.ecommerce.shop_service.repository.ProductRepository;
import com.ecommerce.shop_service.repository.CartRepository;
import com.ecommerce.shop_service.repository.CartItemRepository;
import com.ecommerce.shop_service.repository.OrderRepository;
import com.ecommerce.shop_service.repository.OrderItemRepository;
import com.ecommerce.shop_service.client.InventoryClient;
import com.ecommerce.shop_service.client.WalletClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ShopService {
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private InventoryClient inventoryClient;
    @Autowired
    private WalletClient walletClient;

    public Product createProduct(String name, String description, BigDecimal price, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        return productRepository.save(product);
    }

    public Cart createCart() {
        Cart cart = new Cart();
        return cartRepository.save(cart);
    }

    @Transactional
    public void addToCart(Long cartId, Long productId, int quantity) {// Validate quantity
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }


        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new IllegalArgumentException("Cart with ID " + cartId + " not found"));


        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product with ID " + productId + " not found"));


        if (product.getQuantity() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }


        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (cartItem != null) {

            int newQuantity = cartItem.getQuantity() + quantity;
            if (product.getQuantity() < newQuantity) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }
            cartItem.setQuantity(newQuantity);
        } else {

            cartItem = new CartItem();
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cart.getItems().add(cartItem);
        }


        cartRepository.save(cart);
    }

    public void addToCartFallback(Long cartId, Long productId, int quantity, Throwable t) {
        throw new RuntimeException("Failed to add to cart: " + t.getMessage());
    }

    @CircuitBreaker(name = "payment", fallbackMethod = "createOrderFallback")
    public Order createOrder(Long cartId, String userEmail) {
        Cart cart = cartRepository.findById(cartId).orElseThrow(() -> new RuntimeException("Cart not found"));
        BigDecimal total = cart.getItems().stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.getItems().forEach(item -> inventoryClient.deductStock(item.getProduct().getId(), item.getQuantity()));
        walletClient.processPayment(userEmail, total);

        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setTotalAmount(total);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("COMPLETED");

        Order savedOrder = orderRepository.save(order);
        cart.getItems().forEach(item -> {
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(item.getProduct());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(item.getProduct().getPrice());
            orderItemRepository.save(orderItem);
            savedOrder.getItems().add(orderItem);
        });
        orderRepository.save(savedOrder);

        return savedOrder;
    }

    public Order createOrderFallback(Long cartId, String userEmail, Throwable t) {
        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("FAILED: " + t.getMessage());
        return orderRepository.save(order);
    }
}