package com.bank.system1;

import com.bank.system1.service.RoutingService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoutingServiceTest {

    private final RoutingService svc = new RoutingService(List.of("4"));

    @Test
    void visaCardIsSupported() {
        assertTrue(svc.isSupported("4111111111111111"));
    }

    @Test
    void mastercardIsNotSupported() {
        assertFalse(svc.isSupported("5555444433332222"));
    }

    @Test
    void nullOrBlankNotSupported() {
        assertFalse(svc.isSupported(null));
        assertFalse(svc.isSupported(""));
    }
}
