package com.bank.system1.controller;

import com.bank.system1.dto.TransactionRequest;
import com.bank.system1.dto.TransactionResponse;
import com.bank.system1.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> submit(@Valid @RequestBody TransactionRequest req) {
        TransactionResponse resp = transactionService.handle(req);
        return resp.isSuccess()
                ? ResponseEntity.ok(resp)
                : ResponseEntity.status(402).body(resp);
    }
}
