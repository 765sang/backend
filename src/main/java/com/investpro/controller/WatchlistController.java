package com.investpro.controller;

import com.investpro.dto.AssetDTO;
import com.investpro.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/watchlist")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class WatchlistController {
    
    private final AssetService assetService;
    
    @GetMapping
    public ResponseEntity<List<AssetDTO>> getWatchlist() {
        return ResponseEntity.ok(assetService.getWatchlist());
    }
    
    @PostMapping("/{ticker}")
    public ResponseEntity<AssetDTO> addToWatchlist(@PathVariable String ticker) {
        AssetDTO asset = assetService.addToWatchlist(ticker);
        return ResponseEntity.ok(asset);
    }
    
    @DeleteMapping("/{ticker}")
    public ResponseEntity<AssetDTO> removeFromWatchlist(@PathVariable String ticker) {
        AssetDTO asset = assetService.removeFromWatchlist(ticker);
        return ResponseEntity.ok(asset);
    }
}
