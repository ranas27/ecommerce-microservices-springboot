package com.ecommerce.inventory_service.service;

import com.ecommerce.inventory_service.model.Product;
import com.ecommerce.inventory_service.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Optional;

@Service
public class InventoryService {
    @Autowired
    private ProductRepository productRepository;

    public Product createProduct(String name, String description, BigDecimal price, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setQuantity(quantity);
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        product.setQuantity(quantity);
        return productRepository.save(product);
    }

    public boolean isInStock(Long productId, int quantity) {
        Optional<Product> productOpt = productRepository.findById(productId);
        return productOpt.map(product -> product.getQuantity() >= quantity).orElse(false);
    }

    public void deductStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        if (product.getQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }
        product.setQuantity(product.getQuantity() - quantity);
        productRepository.save(product);
    }
}