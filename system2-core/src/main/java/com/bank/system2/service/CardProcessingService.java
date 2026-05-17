package com.bank.system2.service;

import com.bank.system2.dto.ProcessRequest;
import com.bank.system2.dto.ProcessResponse;
import com.bank.system2.entity.Card;
import com.bank.system2.entity.Transaction;
import com.bank.system2.exception.ProcessingException;
import com.bank.system2.repository.CardRepository;
import com.bank.system2.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

/**
 * Core processing logic for the System 2 service. Handles card lookup,
 * PIN authentication, balance check, balance update, and transaction
 * journal entry — all inside a single DB transaction.
 *
 * IMPORTANT: This service never logs raw card numbers or PINs. Only the
 * last 4 digits and a reference id are logged.
 */
@Service
public class CardProcessingService {

    private static final Logger log = LoggerFactory.getLogger(CardProcessingService.class);

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final CryptoService cryptoService;

    public CardProcessingService(CardRepository cardRepository,
                                 TransactionRepository transactionRepository,
                                 CryptoService cryptoService) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.cryptoService = cryptoService;
    }

    @Transactional
    public ProcessResponse process(ProcessRequest req) {
        String referenceId = req.getReferenceId() != null && !req.getReferenceId().isBlank()
                ? req.getReferenceId() : UUID.randomUUID().toString();

        String lastFour = req.getCardNumber().substring(req.getCardNumber().length() - 4);
        log.info("Processing tx ref={} type={} cardLast4=**** {}", referenceId, req.getType(), lastFour);

        // 1. Card lookup via deterministic hash
        String lookupHash = cryptoService.sha256Hex(req.getCardNumber());
        Optional<Card> cardOpt = cardRepository.findByCardLookupHash(lookupHash);
        if (cardOpt.isEmpty()) {
            recordDeclined(null, lastFour, req, referenceId, "Invalid card");
            return ProcessResponse.declined(referenceId, "Invalid card");
        }
        Card card = cardOpt.get();

        if (!card.isActive()) {
            recordDeclined(card, lastFour, req, referenceId, "Card is inactive");
            return ProcessResponse.declined(referenceId, "Card is inactive");
        }

        // 2. PIN verification via SHA-256 constant-time compare
        if (!cryptoService.verifyPin(req.getPin(), card.getPinHash())) {
            recordDeclined(card, lastFour, req, referenceId, "Invalid PIN");
            return ProcessResponse.declined(referenceId, "Invalid PIN");
        }

        // 3. Apply transaction
        Transaction.Type type = "withdraw".equalsIgnoreCase(req.getType())
                ? Transaction.Type.WITHDRAW : Transaction.Type.TOPUP;

        BigDecimal newBalance;
        if (type == Transaction.Type.WITHDRAW) {
            if (card.getBalance().compareTo(req.getAmount()) < 0) {
                recordDeclined(card, lastFour, req, referenceId, "Insufficient balance");
                return ProcessResponse.declined(referenceId, "Insufficient balance");
            }
            newBalance = card.getBalance().subtract(req.getAmount());
        } else {
            newBalance = card.getBalance().add(req.getAmount());
        }
        card.setBalance(newBalance);
        cardRepository.save(card);

        Transaction tx = Transaction.builder()
                .referenceId(referenceId)
                .card(card)
                .cardLastFour(lastFour)
                .type(type)
                .amount(req.getAmount())
                .status(Transaction.Status.SUCCESS)
                .message(type == Transaction.Type.WITHDRAW ? "Withdrawal successful" : "Top-up successful")
                .balanceAfter(newBalance)
                .build();
        transactionRepository.save(tx);

        log.info("Approved tx ref={} type={} last4={} newBalance={}", referenceId, type, lastFour, newBalance);
        return ProcessResponse.success(referenceId, newBalance, lastFour, tx.getMessage());
    }

    /**
     * Persists a DECLINED journal entry for a transaction that System 1
     * rejected at the gateway (e.g. unsupported card range). No card
     * lookup or balance change happens here — the row exists purely so
     * the admin transaction view sees every attempt.
     */
    @Transactional
    public void journalGatewayDecline(String referenceId, String cardLastFour,
                                      BigDecimal amount, String typeStr, String reason) {
        Transaction.Type type = "withdraw".equalsIgnoreCase(typeStr)
                ? Transaction.Type.WITHDRAW : Transaction.Type.TOPUP;
        Transaction tx = Transaction.builder()
                .referenceId(referenceId)
                .card(null)
                .cardLastFour(cardLastFour)
                .type(type)
                .amount(amount)
                .status(Transaction.Status.DECLINED)
                .message(reason)
                .balanceAfter(null)
                .build();
        transactionRepository.save(tx);
        log.warn("Gateway-declined tx logged ref={} type={} last4={} reason={}", referenceId, type, cardLastFour, reason);
    }

    private void recordDeclined(Card card, String lastFour, ProcessRequest req,
                                String referenceId, String reason) {
        Transaction.Type type = "withdraw".equalsIgnoreCase(req.getType())
                ? Transaction.Type.WITHDRAW : Transaction.Type.TOPUP;
        Transaction tx = Transaction.builder()
                .referenceId(referenceId)
                .card(card)
                .cardLastFour(lastFour)
                .type(type)
                .amount(req.getAmount())
                .status(Transaction.Status.DECLINED)
                .message(reason)
                .balanceAfter(card != null ? card.getBalance() : null)
                .build();
        transactionRepository.save(tx);
        log.warn("Declined tx ref={} type={} last4={} reason={}", referenceId, type, lastFour, reason);
    }
}
