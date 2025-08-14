package com.ecommerce.wallet_service.repository;

import com.ecommerce.wallet_service.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}