package com.bank.system2.controller;

import com.bank.system2.dto.CardView;
import com.bank.system2.dto.TransactionView;
import com.bank.system2.entity.Customer;
import com.bank.system2.repository.CardRepository;
import com.bank.system2.repository.CustomerRepository;
import com.bank.system2.repository.TransactionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerRepository customerRepository;
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;

    public CustomerController(CustomerRepository customerRepository,
                              CardRepository cardRepository,
                              TransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        Customer c = customerRepository.findByUsername(auth.getName()).orElseThrow();
        return ResponseEntity.ok(Map.of(
                "username", c.getUsername(),
                "fullName", c.getFullName(),
                "role", c.getRole().name()
        ));
    }

    @GetMapping("/cards")
    public List<CardView> myCards(Authentication auth) {
        Customer c = customerRepository.findByUsername(auth.getName()).orElseThrow();
        return cardRepository.findByCustomerId(c.getId())
                .stream().map(CardView::from).toList();
    }

    @GetMapping("/transactions")
    public List<TransactionView> myTransactions(Authentication auth) {
        Customer c = customerRepository.findByUsername(auth.getName()).orElseThrow();
        return transactionRepository.findByCard_Customer_IdOrderByCreatedAtDesc(c.getId())
                .stream().map(TransactionView::from).toList();
    }
}
