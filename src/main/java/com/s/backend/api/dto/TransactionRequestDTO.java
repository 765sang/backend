package com.s.backend.api.dto;

import com.s.backend.domain.TransactionSide;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequestDTO {
    private LocalDate executedAt;
    private String symbol;
    private TransactionSide side;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal commission;
}

