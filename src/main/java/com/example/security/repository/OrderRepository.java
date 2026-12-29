package com.example.security.repository;

import com.example.security.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUsername(String username);
    List<Order> findAllByUsernameAndStatus(String username, String status);
    Optional<Order> findByUsernameAndStatus(String username, String status);
}
