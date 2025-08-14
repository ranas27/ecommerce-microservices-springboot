package com.ecommerce.shop_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "wallet-service")
public interface WalletClient {
    @PostMapping("/api/wallet/process-payment")
    boolean processPayment(@RequestParam("userEmail") String userEmail, @RequestParam("amount") BigDecimal amount);
}