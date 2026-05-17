package com.bank.system2.dto;

import com.bank.system2.entity.Card;

import java.math.BigDecimal;

public class CardView {
    private Long id;
    private String lastFour;
    private BigDecimal balance;
    private boolean active;

    public static CardView from(Card c) {
        CardView v = new CardView();
        v.id = c.getId();
        v.lastFour = c.getLastFour();
        v.balance = c.getBalance();
        v.active = c.isActive();
        return v;
    }

    public Long getId() { return id; }
    public String getLastFour() { return lastFour; }
    public BigDecimal getBalance() { return balance; }
    public boolean isActive() { return active; }
}
