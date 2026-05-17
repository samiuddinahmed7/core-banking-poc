package com.bank.system2.repository;

import com.bank.system2.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findAllByOrderByCreatedAtDesc();
    List<Transaction> findByCard_Customer_IdOrderByCreatedAtDesc(Long customerId);
}
