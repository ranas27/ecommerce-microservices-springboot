package com.ecommerce.wallet_service.service;

import com.ecommerce.wallet_service.model.User;
import com.ecommerce.wallet_service.model.Wallet;
import com.ecommerce.wallet_service.model.Transaction;
import com.ecommerce.wallet_service.repository.UserRepository;
import com.ecommerce.wallet_service.repository.WalletRepository;
import com.ecommerce.wallet_service.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class WalletService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private WalletRepository walletRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    public User registerUser(String email, String password) {
        User user = new User();
        user.setEmail(email);
        user.setPassword(password);
        return userRepository.save(user);
    }

    public Wallet createWallet(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(BigDecimal.ZERO);
        return walletRepository.save(wallet);
    }

    public void deposit(Long userId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(userId).orElseThrow(() -> new RuntimeException("Wallet not found"));
        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setType("DEPOSIT");
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    public void withdraw(Long userId, BigDecimal amount) {
        Wallet wallet = walletRepository.findById(userId).orElseThrow(() -> new RuntimeException("Wallet not found"));
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        walletRepository.save(wallet);

        Transaction transaction = new Transaction();
        transaction.setType("WITHDRAWAL");
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transactionRepository.save(transaction);
    }

    public boolean processPayment(String userEmail, BigDecimal amount) {
        User user = userRepository.findByEmail(userEmail);
        if (user == null || user.getWallet() == null) {
            throw new RuntimeException("User or wallet not found");
        }
        try {
            withdraw(user.getId(), amount);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Payment failed: " + e.getMessage());
        }
    }
}