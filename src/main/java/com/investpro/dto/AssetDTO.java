package com.investpro.dto;

import com.investpro.entity.AssetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetDTO {
    private Long id;
    private String ticker;
    private String name;
    private AssetType assetType;
    private BigDecimal currentPrice;
    private BigDecimal priceChange;
    private BigDecimal priceChangePercent;
    private Long marketCap;
    private String sector;
    private BigDecimal peRatio;
    private BigDecimal dividendYield;
    private Boolean isWatchlist;
}
