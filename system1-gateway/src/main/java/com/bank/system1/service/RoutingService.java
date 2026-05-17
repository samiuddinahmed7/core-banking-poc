package com.bank.system1.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Decides whether a given card number is routable to System 2 based on
 * its leading digit(s). Configurable via app.routing.supported-prefixes.
 */
@Service
public class RoutingService {

    private final List<String> supportedPrefixes;

    public RoutingService(@Value("#{'${app.routing.supported-prefixes}'.split(',')}") List<String> supportedPrefixes) {
        this.supportedPrefixes = supportedPrefixes;
    }

    public boolean isSupported(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) return false;
        return supportedPrefixes.stream().anyMatch(cardNumber::startsWith);
    }
}
