package com.bank.system2.config;

import com.bank.system2.entity.Card;
import com.bank.system2.entity.Customer;
import com.bank.system2.repository.CardRepository;
import com.bank.system2.repository.CustomerRepository;
import com.bank.system2.service.CryptoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * Seeds the in-memory H2 database with a small set of customers and
 * cards so the POC is demoable out of the box.
 *
 * <p>Demo credentials are printed to stdout on startup.</p>
 */
@Configuration
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    @Bean
    public CommandLineRunner seed(CustomerRepository customerRepo,
                                  CardRepository cardRepo,
                                  CryptoService crypto) {
        return args -> {
            if (customerRepo.count() > 0) return;

            Customer admin = customerRepo.save(Customer.builder()
                    .username("admin")
                    .passwordHash(crypto.sha256Hex("admin123"))
                    .fullName("Super Admin")
                    .role(Customer.Role.SUPER_ADMIN)
                    .build());

            Customer alice = customerRepo.save(Customer.builder()
                    .username("alice")
                    .passwordHash(crypto.sha256Hex("alice123"))
                    .fullName("Alice Johnson")
                    .role(Customer.Role.CUSTOMER)
                    .build());

            Customer bob = customerRepo.save(Customer.builder()
                    .username("bob")
                    .passwordHash(crypto.sha256Hex("bob123"))
                    .fullName("Bob Smith")
                    .role(Customer.Role.CUSTOMER)
                    .build());

            seedCard(cardRepo, crypto, "4111111111111111", "1234", new BigDecimal("1500.00"), alice);
            seedCard(cardRepo, crypto, "4222222222222222", "5678", new BigDecimal("250.50"), bob);
            // A non-Visa card used to demonstrate System 1 declining unsupported ranges
            seedCard(cardRepo, crypto, "5555444433332222", "9999", new BigDecimal("500.00"), bob);

            log.info("====================================================");
            log.info("Seeded demo accounts:");
            log.info("  admin / admin123  (SUPER_ADMIN)");
            log.info("  alice / alice123  (CUSTOMER)  card 4111111111111111 pin 1234 balance 1500.00");
            log.info("  bob   / bob123    (CUSTOMER)  card 4222222222222222 pin 5678 balance  250.50");
            log.info("  bob   / bob123    (CUSTOMER)  card 5555444433332222 pin 9999 (unsupported range)");
            log.info("====================================================");
        };
    }

    private void seedCard(CardRepository cardRepo, CryptoService crypto,
                          String cardNumber, String pin, BigDecimal balance, Customer owner) {
        cardRepo.save(Card.builder()
                .cardLookupHash(crypto.sha256Hex(cardNumber))
                .encryptedCardNumber(crypto.encryptCardNumber(cardNumber))
                .lastFour(cardNumber.substring(cardNumber.length() - 4))
                .pinHash(crypto.sha256Hex(pin))
                .balance(balance)
                .active(true)
                .customer(owner)
                .build());
    }
}
