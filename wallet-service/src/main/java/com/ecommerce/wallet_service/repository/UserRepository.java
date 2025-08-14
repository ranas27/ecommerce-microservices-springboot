package com.ecommerce.wallet_service.repository;

import com.ecommerce.wallet_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
}