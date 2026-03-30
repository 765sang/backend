package com.investpro.controller;

import com.investpro.dto.AssetDTO;
import com.investpro.entity.AssetType;
import com.investpro.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/portfolio")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class PortfolioController {
    
    private final AssetService assetService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getPortfolioOverview() {
        Map<String, Object> portfolio = new HashMap<>();
        portfolio.put("name", "My main portfolio");
        portfolio.put("value", 125430.50);
        portfolio.put("unrealizedGain", 12540.75);
        portfolio.put("realizedGain", 5230.25);
        portfolio.put("totalGain", 17771.00);
        portfolio.put("percentageGain", 16.4);
        return ResponseEntity.ok(portfolio);
    }
    
    @GetMapping("/holdings")
    public ResponseEntity<List<AssetDTO>> getHoldings() {
        return ResponseEntity.ok(assetService.getAllAssets());
    }
    
    @GetMapping("/diversification")
    public ResponseEntity<Map<String, Object>> getDiversification() {
        Map<String, Object> diversification = new HashMap<>();
        
        // By Asset Type
        Map<String, Object> byAssets = new HashMap<>();
        byAssets.put("STOCKS", assetService.getAssetsByType(AssetType.STOCKS).size());
        byAssets.put("CRYPTO", assetService.getAssetsByType(AssetType.CRYPTO).size());
        byAssets.put("ETFS", assetService.getAssetsByType(AssetType.ETFS).size());
        byAssets.put("BONDS", assetService.getAssetsByType(AssetType.BONDS).size());
        
        diversification.put("byAssets", byAssets);
        return ResponseEntity.ok(diversification);
    }
    
    @GetMapping("/risks")
    public ResponseEntity<Map<String, Object>> getRisks() {
        Map<String, Object> risks = new HashMap<>();
        risks.put("beta", Map.of("value", 1.24, "benchmark", 1.0, "description", "More volatile than market"));
        risks.put("sharpeRatio", Map.of("value", 1.85, "benchmark", 1.0, "description", "Good risk-adjusted returns"));
        risks.put("sortinoRatio", Map.of("value", 2.42, "benchmark", 1.5, "description", "Excellent downside protection"));
        return ResponseEntity.ok(risks);
    }
}
