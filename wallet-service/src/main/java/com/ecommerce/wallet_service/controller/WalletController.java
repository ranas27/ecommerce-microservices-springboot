package com.ecommerce.wallet_service.controller;

import com.ecommerce.wallet_service.model.User;
import com.ecommerce.wallet_service.model.Wallet;
import com.ecommerce.wallet_service.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {
    @Autowired
    private WalletService walletService;

    @PostMapping("/register")
    public User register(@RequestParam String email, @RequestParam String password) {
        return walletService.registerUser(email, password);
    }

    @PostMapping("/create")
    public Wallet createWallet(@RequestParam Long userId) {
        return walletService.createWallet(userId);
    }

    @PostMapping("/deposit")
    public void deposit(@RequestParam Long userId, @RequestParam BigDecimal amount) {
        walletService.deposit(userId, amount);
    }

    @PostMapping("/withdraw")
    public void withdraw(@RequestParam Long userId, @RequestParam BigDecimal amount) {
        walletService.withdraw(userId, amount);
    }

    @PostMapping("/process-payment")
    public boolean processPayment(@RequestParam String userEmail, @RequestParam BigDecimal amount) {
        return walletService.processPayment(userEmail, amount);
    }
}