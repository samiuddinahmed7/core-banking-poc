package com.bank.system2.service;

import com.bank.system2.dto.AuthDtos.LoginRequest;
import com.bank.system2.dto.AuthDtos.LoginResponse;
import com.bank.system2.entity.Customer;
import com.bank.system2.repository.CustomerRepository;
import com.bank.system2.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;
    private final CryptoService cryptoService;
    private final JwtService jwtService;

    public AuthService(CustomerRepository customerRepository,
                       CryptoService cryptoService,
                       JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.cryptoService = cryptoService;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest req) {
        Customer c = customerRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        String hashed = cryptoService.sha256Hex(req.getPassword());
        if (!hashed.equals(c.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        String token = jwtService.generateToken(c.getUsername(), c.getRole().name());
        return new LoginResponse(token, c.getUsername(), c.getRole().name(), c.getFullName());
    }
}
