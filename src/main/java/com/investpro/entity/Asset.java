package com.investpro.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "asset")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 10)
    private String ticker;
    
    @Column(nullable = false, length = 255)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetType assetType;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal currentPrice;
    
    @Column(precision = 15, scale = 2)
    private BigDecimal priceChange;
    
    @Column(precision = 10, scale = 4)
    private BigDecimal priceChangePercent;
    
    @Column
    private Long marketCap;
    
    @Column(length = 100)
    private String sector;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal peRatio;
    
    @Column(precision = 10, scale = 4)
    private BigDecimal dividendYield;
    
    @Column(nullable = false)
    private Boolean isWatchlist = false;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
