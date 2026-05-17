package com.bank.system2.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "cards", indexes = {
        @Index(name = "idx_card_lookup", columnList = "cardLookupHash", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Deterministic SHA-256 hash of the card number, used for O(1) lookup
     * without storing the plaintext card number.
     */
    @Column(nullable = false, unique = true, length = 128)
    private String cardLookupHash;

    /**
     * AES-GCM encrypted card number (base64). Decryptable only with the
     * server-side master key. Never exposed via API.
     */
    @Column(nullable = false, length = 512)
    private String encryptedCardNumber;

    /**
     * Last 4 digits for safe display purposes.
     */
    @Column(nullable = false, length = 4)
    private String lastFour;

    /**
     * SHA-256 hash (hex) of the PIN. Plain PIN is never stored.
     */
    @Column(nullable = false, length = 128)
    private String pinHash;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false)
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (balance == null) balance = BigDecimal.ZERO;
    }
}
