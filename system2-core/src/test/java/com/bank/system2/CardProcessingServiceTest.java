package com.bank.system2;

import com.bank.system2.dto.ProcessRequest;
import com.bank.system2.dto.ProcessResponse;
import com.bank.system2.entity.Card;
import com.bank.system2.entity.Customer;
import com.bank.system2.repository.CardRepository;
import com.bank.system2.repository.CustomerRepository;
import com.bank.system2.repository.TransactionRepository;
import com.bank.system2.service.CardProcessingService;
import com.bank.system2.service.CryptoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CardProcessingServiceTest {

    @Autowired CardProcessingService processing;
    @Autowired CardRepository cardRepo;
    @Autowired CustomerRepository customerRepo;
    @Autowired TransactionRepository txRepo;
    @Autowired CryptoService crypto;

    Customer customer;

    @BeforeEach
    void seed() {
        txRepo.deleteAll();
        cardRepo.deleteAll();
        customerRepo.deleteAll();
        customer = customerRepo.save(Customer.builder()
                .username("testuser").passwordHash(crypto.sha256Hex("x"))
                .fullName("Test").role(Customer.Role.CUSTOMER).build());
        cardRepo.save(Card.builder()
                .cardLookupHash(crypto.sha256Hex("4111111111111111"))
                .encryptedCardNumber(crypto.encryptCardNumber("4111111111111111"))
                .lastFour("1111")
                .pinHash(crypto.sha256Hex("1234"))
                .balance(new BigDecimal("100.00"))
                .active(true)
                .customer(customer).build());
    }

    private ProcessRequest req(String card, String pin, String amount, String type) {
        ProcessRequest r = new ProcessRequest();
        r.setCardNumber(card); r.setPin(pin);
        r.setAmount(new BigDecimal(amount)); r.setType(type);
        return r;
    }

    @Test
    void successfulTopup() {
        ProcessResponse r = processing.process(req("4111111111111111", "1234", "50.00", "topup"));
        assertTrue(r.isSuccess());
        assertEquals(0, r.getBalanceAfter().compareTo(new BigDecimal("150.00")));
    }

    @Test
    void successfulWithdrawal() {
        ProcessResponse r = processing.process(req("4111111111111111", "1234", "40.00", "withdraw"));
        assertTrue(r.isSuccess());
        assertEquals(0, r.getBalanceAfter().compareTo(new BigDecimal("60.00")));
    }

    @Test
    void invalidPinDeclined() {
        ProcessResponse r = processing.process(req("4111111111111111", "0000", "10.00", "topup"));
        assertFalse(r.isSuccess());
        assertEquals("Invalid PIN", r.getMessage());
    }

    @Test
    void invalidCardDeclined() {
        ProcessResponse r = processing.process(req("4000000000000000", "1234", "10.00", "topup"));
        assertFalse(r.isSuccess());
        assertEquals("Invalid card", r.getMessage());
    }

    @Test
    void insufficientBalanceDeclined() {
        ProcessResponse r = processing.process(req("4111111111111111", "1234", "9999.00", "withdraw"));
        assertFalse(r.isSuccess());
        assertEquals("Insufficient balance", r.getMessage());
    }
}
