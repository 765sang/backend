package com.s.backend.api.controller;

import com.s.backend.api.dto.PortfolioSummaryResponseDTO;
import com.s.backend.api.dto.TransactionRequestDTO;
import com.s.backend.service.PortfolioService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.RequestEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/transactions")
@Tag(name = "Transactions", description = "Portfolio buy/sell operations")
public class TransactionController {
    private final PortfolioService portfolioService;

    public TransactionController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @PostMapping
    @Operation(summary = "Create transaction", description = "Add BUY/SELL transaction and return the updated portfolio summary.")
    public ResponseEntity<PortfolioSummaryResponseDTO> create(
            @Parameter(description = "Transaction request body") RequestEntity<TransactionRequestDTO> requestEntity
    ) {
        portfolioService.addTransaction(requestEntity.getBody());
        return ResponseEntity.status(HttpStatus.OK).body(portfolioService.getSummary());
    }
}

