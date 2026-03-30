package com.investpro.service;

import com.investpro.dto.AssetDTO;
import com.investpro.entity.Asset;
import com.investpro.entity.AssetType;
import com.investpro.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetService {
    
    private final AssetRepository assetRepository;
    
    public List<AssetDTO> getAllAssets() {
        return assetRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public AssetDTO getAssetByTicker(String ticker) {
        return assetRepository.findByTicker(ticker)
                .map(this::convertToDTO)
                .orElse(null);
    }
    
    public List<AssetDTO> getWatchlist() {
        return assetRepository.findByIsWatchlistTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AssetDTO> getAssetsByType(AssetType assetType) {
        return assetRepository.findByAssetType(assetType).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<AssetDTO> searchAssets(String query) {
        return assetRepository.findByTickerContainingIgnoreCaseOrNameContainingIgnoreCase(query, query)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public AssetDTO addToWatchlist(String ticker) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));
        asset.setIsWatchlist(true);
        Asset saved = assetRepository.save(asset);
        return convertToDTO(saved);
    }
    
    public AssetDTO removeFromWatchlist(String ticker) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));
        asset.setIsWatchlist(false);
        Asset saved = assetRepository.save(asset);
        return convertToDTO(saved);
    }
    
    public AssetDTO createAsset(AssetDTO assetDTO) {
        Asset asset = convertToEntity(assetDTO);
        Asset saved = assetRepository.save(asset);
        return convertToDTO(saved);
    }
    
    public AssetDTO updateAsset(String ticker, AssetDTO assetDTO) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));
        
        if (assetDTO.getName() != null) asset.setName(assetDTO.getName());
        if (assetDTO.getCurrentPrice() != null) asset.setCurrentPrice(assetDTO.getCurrentPrice());
        if (assetDTO.getPriceChange() != null) asset.setPriceChange(assetDTO.getPriceChange());
        if (assetDTO.getPriceChangePercent() != null) asset.setPriceChangePercent(assetDTO.getPriceChangePercent());
        if (assetDTO.getMarketCap() != null) asset.setMarketCap(assetDTO.getMarketCap());
        if (assetDTO.getSector() != null) asset.setSector(assetDTO.getSector());
        if (assetDTO.getPeRatio() != null) asset.setPeRatio(assetDTO.getPeRatio());
        if (assetDTO.getDividendYield() != null) asset.setDividendYield(assetDTO.getDividendYield());
        
        Asset saved = assetRepository.save(asset);
        return convertToDTO(saved);
    }
    
    public void deleteAsset(String ticker) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));
        assetRepository.delete(asset);
    }
    
    private AssetDTO convertToDTO(Asset asset) {
        return AssetDTO.builder()
                .id(asset.getId())
                .ticker(asset.getTicker())
                .name(asset.getName())
                .assetType(asset.getAssetType())
                .currentPrice(asset.getCurrentPrice())
                .priceChange(asset.getPriceChange())
                .priceChangePercent(asset.getPriceChangePercent())
                .marketCap(asset.getMarketCap())
                .sector(asset.getSector())
                .peRatio(asset.getPeRatio())
                .dividendYield(asset.getDividendYield())
                .isWatchlist(asset.getIsWatchlist())
                .build();
    }
    
    private Asset convertToEntity(AssetDTO assetDTO) {
        return Asset.builder()
                .ticker(assetDTO.getTicker())
                .name(assetDTO.getName())
                .assetType(assetDTO.getAssetType())
                .currentPrice(assetDTO.getCurrentPrice())
                .priceChange(assetDTO.getPriceChange())
                .priceChangePercent(assetDTO.getPriceChangePercent())
                .marketCap(assetDTO.getMarketCap())
                .sector(assetDTO.getSector())
                .peRatio(assetDTO.getPeRatio())
                .dividendYield(assetDTO.getDividendYield())
                .isWatchlist(false)
                .build();
    }
}
