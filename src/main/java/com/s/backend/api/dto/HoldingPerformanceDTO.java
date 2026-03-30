package com.s.backend.api.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HoldingPerformanceDTO {
    private String symbol;
    private BigDecimal value;
    private BigDecimal unrealizedGain;
    private BigDecimal realizedGain;
    private BigDecimal changePercent;
}

