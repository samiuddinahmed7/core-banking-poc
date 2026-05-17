package com.bank.system2.controller;

import com.bank.system2.dto.GatewayDeclineRequest;
import com.bank.system2.dto.ProcessRequest;
import com.bank.system2.dto.ProcessResponse;
import com.bank.system2.service.CardProcessingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Internal API used by System 1 (the transaction gateway) to submit
 * card-bearing transactions. Not exposed to end users; in a real
 * deployment this would be reachable only over a private network /
 * service mesh with mTLS.
 */
@RestController
@RequestMapping("/api/internal")
public class InternalProcessingController {

    private final CardProcessingService processingService;

    public InternalProcessingController(CardProcessingService processingService) {
        this.processingService = processingService;
    }

    @PostMapping("/process")
    public ResponseEntity<ProcessResponse> process(@Valid @RequestBody ProcessRequest req) {
        ProcessResponse resp = processingService.process(req);
        return resp.isSuccess()
                ? ResponseEntity.ok(resp)
                : ResponseEntity.status(402).body(resp);
    }

    @PostMapping("/journal-gateway-decline")
    public ResponseEntity<?> journalGatewayDecline(@Valid @RequestBody GatewayDeclineRequest req) {
        processingService.journalGatewayDecline(req.getReferenceId(), req.getCardLastFour(),
                req.getAmount(), req.getType(), req.getReason());
        return ResponseEntity.ok(Map.of("status", "LOGGED", "referenceId", req.getReferenceId()));
    }
}
