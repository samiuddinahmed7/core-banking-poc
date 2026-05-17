package com.bank.system1.service;

import com.bank.system1.client.System2Client;
import com.bank.system1.dto.TransactionRequest;
import com.bank.system1.dto.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final RoutingService routingService;
    private final System2Client system2Client;

    public TransactionService(RoutingService routingService, System2Client system2Client) {
        this.routingService = routingService;
        this.system2Client = system2Client;
    }

    public TransactionResponse handle(TransactionRequest req) {
        String referenceId = UUID.randomUUID().toString();
        String last4 = req.getCardNumber().substring(req.getCardNumber().length() - 4);
        log.info("System1 received tx ref={} type={} last4={}", referenceId, req.getType(), last4);

        if (!routingService.isSupported(req.getCardNumber())) {
            log.warn("Routing declined ref={} last4={} reason=unsupported_range", referenceId, last4);
            system2Client.journalGatewayDecline(last4, req.getAmount(), req.getType(),
                    referenceId, "Card range not supported");
            return TransactionResponse.declined(referenceId, "Card range not supported");
        }
        return system2Client.process(req.getCardNumber(), req.getPin(),
                req.getAmount(), req.getType(), referenceId);
    }
}
