package com.s.backend.api.controller;

import com.s.backend.api.dto.*;
import com.s.backend.service.PortfolioService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Portfolio dashboard data")
public class DashboardController {
    private final PortfolioService portfolioService;

    public DashboardController(PortfolioService portfolioService) {
        this.portfolioService = portfolioService;
    }

    @GetMapping("/summary")
    @Operation(summary = "Portfolio summary", description = "Returns current portfolio value and gain breakdown.")
    public ResponseEntity<PortfolioSummaryResponseDTO> summary() {
        return ResponseEntity.ok(portfolioService.getSummary());
    }

    @GetMapping("/performance")
    @Operation(summary = "Portfolio performance curve", description = "Returns historical portfolio value points for chart rendering.")
    public ResponseEntity<List<PortfolioPerformancePointDTO>> performance() {
        return ResponseEntity.ok(portfolioService.getPerformancePoints());
    }

    @GetMapping("/holdings")
    @Operation(summary = "Holdings performance", description = "Returns holdings list with value and gain percentages.")
    public ResponseEntity<List<HoldingPerformanceDTO>> holdings() {
        return ResponseEntity.ok(portfolioService.getHoldings());
    }

    @GetMapping("/risk")
    @Operation(summary = "Risk assessment", description = "Returns beta/volatility/Sharpe/Sortino and a risk text summary.")
    public ResponseEntity<RiskAssessmentDTO> risk() {
        return ResponseEntity.ok(portfolioService.getRiskAssessment());
    }
}

