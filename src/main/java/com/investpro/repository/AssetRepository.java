package com.investpro.repository;

import com.investpro.entity.Asset;
import com.investpro.entity.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long> {
    Optional<Asset> findByTicker(String ticker);
    List<Asset> findByIsWatchlistTrue();
    List<Asset> findByAssetType(AssetType assetType);
    List<Asset> findByNameContainingIgnoreCase(String name);
    List<Asset> findByTickerContainingIgnoreCaseOrNameContainingIgnoreCase(String ticker, String name);
}
