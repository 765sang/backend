package com.investpro.controller;

import com.investpro.dto.AssetDTO;
import com.investpro.entity.AssetType;
import com.investpro.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/stocks")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AssetController {
    
    private final AssetService assetService;
    
    @GetMapping
    public ResponseEntity<List<AssetDTO>> getAllAssets() {
        return ResponseEntity.ok(assetService.getAllAssets());
    }
    
    @GetMapping("/{ticker}")
    public ResponseEntity<AssetDTO> getAssetByTicker(@PathVariable String ticker) {
        AssetDTO asset = assetService.getAssetByTicker(ticker);
        if (asset == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(asset);
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<AssetDTO>> searchAssets(@RequestParam String query) {
        return ResponseEntity.ok(assetService.searchAssets(query));
    }
    
    @GetMapping("/type/{assetType}")
    public ResponseEntity<List<AssetDTO>> getAssetsByType(@PathVariable AssetType assetType) {
        return ResponseEntity.ok(assetService.getAssetsByType(assetType));
    }
    
    @GetMapping("/prices")
    public ResponseEntity<List<AssetDTO>> getPrices(@RequestParam List<String> tickers) {
        List<AssetDTO> assets = tickers.stream()
                .map(assetService::getAssetByTicker)
                .filter(asset -> asset != null)
                .toList();
        return ResponseEntity.ok(assets);
    }
    
    @PostMapping
    public ResponseEntity<AssetDTO> createAsset(@RequestBody AssetDTO assetDTO) {
        AssetDTO created = assetService.createAsset(assetDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/{ticker}")
    public ResponseEntity<AssetDTO> updateAsset(@PathVariable String ticker, @RequestBody AssetDTO assetDTO) {
        AssetDTO updated = assetService.updateAsset(ticker, assetDTO);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{ticker}")
    public ResponseEntity<Void> deleteAsset(@PathVariable String ticker) {
        assetService.deleteAsset(ticker);
        return ResponseEntity.noContent().build();
    }
}
