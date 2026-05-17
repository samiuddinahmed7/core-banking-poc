package com.bank.system1.client;

import com.bank.system1.dto.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Reactive HTTP client to System 2's internal processing API. Maps a
 * non-2xx response into a declined transaction response (rather than an
 * exception) so the controller layer stays simple.
 */
@Component
public class System2Client {

    private static final Logger log = LoggerFactory.getLogger(System2Client.class);

    private final WebClient webClient;

    public System2Client(@Value("${app.system2.base-url}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    /**
     * Best-effort: tells System 2 to record a journal entry for a transaction
     * the gateway refused before any card lookup (unsupported BIN range).
     * Failures here must never propagate — the gateway's own response is
     * already correct; missing journal entries are a reporting nuisance,
     * not a correctness bug.
     */
    public void journalGatewayDecline(String cardLastFour, BigDecimal amount, String type,
                                      String referenceId, String reason) {
        var payload = Map.of(
                "referenceId", referenceId,
                "cardLastFour", cardLastFour,
                "amount", amount,
                "type", type,
                "reason", reason
        );
        try {
            webClient.post()
                    .uri("/api/internal/journal-gateway-decline")
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            log.warn("Failed to journal gateway-decline ref={} reason={}: {}",
                    referenceId, reason, e.getMessage());
        }
    }

    public TransactionResponse process(String cardNumber, String pin, BigDecimal amount,
                                       String type, String referenceId) {
        var payload = Map.of(
                "cardNumber", cardNumber,
                "pin", pin,
                "amount", amount,
                "type", type,
                "referenceId", referenceId
        );
        return webClient.post()
                .uri("/api/internal/process")
                .bodyValue(payload)
                .retrieve()
                .onStatus(HttpStatusCode::isError, resp -> resp.bodyToMono(TransactionResponse.class)
                        .flatMap(body -> reactor.core.publisher.Mono.error(
                                new System2DeclinedException(body))))
                .bodyToMono(TransactionResponse.class)
                .onErrorResume(System2DeclinedException.class,
                        ex -> reactor.core.publisher.Mono.just(ex.getResponse()))
                .block();
    }

    public static class System2DeclinedException extends RuntimeException {
        private final TransactionResponse response;
        public System2DeclinedException(TransactionResponse r) { this.response = r; }
        public TransactionResponse getResponse() { return response; }
    }
}
