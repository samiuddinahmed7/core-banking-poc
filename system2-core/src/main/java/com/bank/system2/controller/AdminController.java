package com.bank.system2.controller;

import com.bank.system2.dto.TransactionView;
import com.bank.system2.repository.TransactionRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final TransactionRepository transactionRepository;

    public AdminController(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/transactions")
    public List<TransactionView> allTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc()
                .stream().map(TransactionView::from).toList();
    }
}
