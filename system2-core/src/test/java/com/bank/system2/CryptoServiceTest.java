package com.bank.system2;

import com.bank.system2.service.CryptoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class CryptoServiceTest {

    private CryptoService crypto;

    @BeforeEach
    void setUp() {
        crypto = new CryptoService();
        ReflectionTestUtils.setField(crypto, "base64Key", "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=");
        crypto.init();
    }

    @Test
    void sha256IsDeterministic() {
        assertEquals(crypto.sha256Hex("1234"), crypto.sha256Hex("1234"));
        assertNotEquals(crypto.sha256Hex("1234"), crypto.sha256Hex("1235"));
    }

    @Test
    void pinVerificationMatchesHash() {
        String hash = crypto.sha256Hex("1234");
        assertTrue(crypto.verifyPin("1234", hash));
        assertFalse(crypto.verifyPin("0000", hash));
    }

    @Test
    void aesRoundTripRecoversCardNumber() {
        String card = "4111111111111111";
        String enc = crypto.encryptCardNumber(card);
        assertNotEquals(card, enc);
        assertEquals(card, crypto.decryptCardNumber(enc));
    }

    @Test
    void aesEncryptionUsesFreshIvEachCall() {
        String card = "4111111111111111";
        assertNotEquals(crypto.encryptCardNumber(card), crypto.encryptCardNumber(card));
    }
}
