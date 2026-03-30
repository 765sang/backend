package com.s.backend.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "market_quote")
public class MarketQuote {
    @Id
    @Column(length = 32)
    private String symbol;

    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal currentPrice;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public MarketQuote() {
    }

    public MarketQuote(String symbol, BigDecimal currentPrice, LocalDateTime updatedAt) {
        this.symbol = symbol;
        this.currentPrice = currentPrice;
        this.updatedAt = updatedAt;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public BigDecimal getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(BigDecimal currentPrice) {
        this.currentPrice = currentPrice;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

