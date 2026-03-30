-- Create database
CREATE DATABASE IF NOT EXISTS asset;
USE asset;

-- Create asset table
CREATE TABLE IF NOT EXISTS asset (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    ticker VARCHAR(10) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    asset_type ENUM('STOCKS', 'CRYPTO', 'ETFS', 'BONDS') NOT NULL,
    current_price DECIMAL(15, 2) NOT NULL,
    price_change DECIMAL(15, 2),
    price_change_percent DECIMAL(10, 4),
    market_cap BIGINT,
    sector VARCHAR(100),
    pe_ratio DECIMAL(10, 2),
    dividend_yield DECIMAL(10, 4),
    is_watchlist BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert sample data
INSERT INTO asset (ticker, name, asset_type, current_price, price_change, price_change_percent, market_cap, sector, pe_ratio, dividend_yield, is_watchlist) VALUES
('AAPL', 'Apple Inc.', 'STOCKS', 182.45, 5.32, 3.01, 2850000000000, 'Technology', 28.5, 0.42, false),
('MSFT', 'Microsoft Corporation', 'STOCKS', 415.32, 12.45, 3.09, 3090000000000, 'Technology', 35.2, 0.72, false),
('NVDA', 'NVIDIA Corporation', 'STOCKS', 875.28, 125.40, 16.74, 2150000000000, 'Technology', 65.3, 0.03, false),
('TSLA', 'Tesla Inc.', 'STOCKS', 238.45, -12.55, -5.01, 750000000000, 'Consumer Cyclical', 68.9, 0.0, false),
('AMZN', 'Amazon.com Inc.', 'STOCKS', 198.72, 8.32, 4.37, 2050000000000, 'Consumer Cyclical', 52.1, 0.0, false),
('GOOGL', 'Alphabet Inc.', 'STOCKS', 142.58, 3.25, 2.33, 1850000000000, 'Technology', 24.7, 0.0, false),
('META', 'Meta Platforms Inc.', 'STOCKS', 512.45, 45.32, 9.71, 1300000000000, 'Technology', 28.3, 0.0, false),
('NFLX', 'Netflix Inc.', 'STOCKS', 285.92, 15.42, 5.71, 125000000000, 'Consumer Cyclical', 42.5, 0.0, false),
('JPM', 'JPMorgan Chase & Co.', 'STOCKS', 198.35, 5.12, 2.65, 550000000000, 'Financial', 12.8, 2.85, false),
('BAC', 'Bank of America Corporation', 'STOCKS', 42.18, 1.25, 3.06, 380000000000, 'Financial', 11.2, 2.65, false),
('KO', 'The Coca-Cola Company', 'STOCKS', 62.45, 1.85, 3.05, 270000000000, 'Consumer Staples', 26.3, 3.12, false),
('NKE', 'Nike Inc.', 'STOCKS', 78.92, -2.15, -2.65, 120000000000, 'Consumer Cyclical', 32.1, 1.25, false),
('AMD', 'Advanced Micro Devices Inc.', 'STOCKS', 185.32, 12.45, 7.22, 300000000000, 'Technology', 45.8, 0.0, false),
('TSM', 'Taiwan Semiconductor Manufacturing Company Limited', 'STOCKS', 168.45, 8.92, 5.60, 880000000000, 'Technology', 18.5, 1.85, false),
('BABA', 'Alibaba Group Holding Limited', 'STOCKS', 92.35, 4.15, 4.70, 250000000000, 'Consumer Cyclical', 22.1, 0.0, false),
('BTCUSD', 'Bitcoin', 'CRYPTO', 45000.00, 2000.00, 4.65, NULL, NULL, NULL, NULL, false),
('ETHUSD', 'Ethereum', 'CRYPTO', 2500.00, 100.00, 4.17, NULL, NULL, NULL, NULL, false),
('SPY', 'SPDR S&P 500 ETF Trust', 'ETFS', 450.00, 10.00, 2.27, NULL, NULL, NULL, NULL, false),
('QQQ', 'Invesco QQQ Trust', 'ETFS', 380.00, 15.00, 4.11, NULL, NULL, NULL, NULL, false),
('BND', 'Vanguard Total Bond Market ETF', 'BONDS', 75.00, 0.50, 0.67, NULL, NULL, NULL, NULL, false);
