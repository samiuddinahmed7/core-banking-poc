package com.bank.system2.repository;

import com.bank.system2.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByCardLookupHash(String cardLookupHash);
    List<Card> findByCustomerId(Long customerId);
}
