package com.s.backend.config;

import com.s.backend.api.dto.PortfolioSummaryResponseDTO;
import com.s.backend.api.dto.RiskAssessmentDTO;
import com.s.backend.domain.*;
import com.s.backend.domain.repository.DashboardDataRepository;
import com.s.backend.service.PortfolioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {
    private final DashboardDataRepository dashboardRepository;
    private final PortfolioService portfolioService;

    private static final MathContext MC = new MathContext(18);

    public DataInitializer(DashboardDataRepository dashboardRepository,
                             PortfolioService portfolioService) {
        this.dashboardRepository = dashboardRepository;
        this.portfolioService = portfolioService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (dashboardRepository.countPortfolioValuePoints() > 0) {
            return; // already seeded
        }

        // 1) Seed market quotes (used as current prices)
        List<MarketQuote> quotes = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        quotes.add(new MarketQuote("NVDA", new BigDecimal("850.50"), now));
        quotes.add(new MarketQuote("BTC", new BigDecimal("67000"), now));
        quotes.add(new MarketQuote("ETH", new BigDecimal("3200"), now));
        quotes.add(new MarketQuote("AAPL", new BigDecimal("168.20"), now));
        quotes.add(new MarketQuote("MSFT", new BigDecimal("415.60"), now));
        quotes.add(new MarketQuote("NFLX", new BigDecimal("530.10"), now));
        quotes.add(new MarketQuote("KO", new BigDecimal("64.25"), now));
        quotes.add(new MarketQuote("NKE", new BigDecimal("73.15"), now));

        dashboardRepository.saveAllMarketQuotes(quotes);

        // 2) Seed transactions over the last ~60 days
        LocalDate end = LocalDate.now();
        LocalDate txStart = end.minusDays(60);

        List<PortfolioTransaction> txs = new ArrayList<>();
        List<String> symbols = quotes.stream().map(MarketQuote::getSymbol).toList();
        for (int i = 0; i < symbols.size(); i++) {
            String symbol = symbols.get(i).toUpperCase(Locale.ROOT);

            BigDecimal currentPrice = dashboardRepository.findQuoteBySymbol(symbol).orElseThrow().getCurrentPrice();
            BigDecimal baseQty = new BigDecimal(5 + i, MC);

            // BUY #1
            txs.add(new PortfolioTransaction(
                    txStart.plusDays(i * 2 + 1),
                    symbol,
                    TransactionSide.BUY,
                    baseQty,
                    currentPrice.multiply(new BigDecimal("0.86").add(new BigDecimal(i).multiply(new BigDecimal("0.01"))), MC),
                    BigDecimal.ZERO
            ));

            // BUY #2
            txs.add(new PortfolioTransaction(
                    txStart.plusDays(i * 2 + 13),
                    symbol,
                    TransactionSide.BUY,
                    baseQty.add(new BigDecimal(i % 3), MC),
                    currentPrice.multiply(new BigDecimal("0.93").add(new BigDecimal(i).multiply(new BigDecimal("0.006"))), MC),
                    BigDecimal.ZERO
            ));

            // Optional SELL to create realized gain/loss
            if (i % 2 == 0) {
                BigDecimal sellQty = baseQty.divide(new BigDecimal("2"), MC);
                txs.add(new PortfolioTransaction(
                        txStart.plusDays(i * 2 + 28),
                        symbol,
                        TransactionSide.SELL,
                        sellQty,
                        currentPrice.multiply(new BigDecimal("1.02").add(new BigDecimal(i).multiply(new BigDecimal("0.008"))), MC),
                        BigDecimal.ZERO
                ));
            }

            // Final BUY to make holdings non-zero
            txs.add(new PortfolioTransaction(
                    txStart.plusDays(i * 2 + 40),
                    symbol,
                    TransactionSide.BUY,
                    baseQty.subtract(new BigDecimal("1"), MC),
                    currentPrice.multiply(new BigDecimal("0.90").add(new BigDecimal(i).multiply(new BigDecimal("0.004"))), MC),
                    BigDecimal.ZERO
            ));
        }

        dashboardRepository.saveAllTransactions(txs);

        // 3) Seed portfolio + benchmark value points (last 30 days)
        PortfolioSummaryResponseDTO summary = portfolioService.getSummary();
        BigDecimal portfolioTotal = summary.getPortfolioValue();
        BigDecimal benchmarkTotal = portfolioTotal.multiply(new BigDecimal("0.97"), MC);

        int pointsDays = 30;
        LocalDate pointStart = end.minusDays(pointsDays - 1);

        List<PortfolioValuePoint> portfolioPoints = new ArrayList<>();
        List<BenchmarkValuePoint> benchmarkPoints = new ArrayList<>();

        for (int d = 0; d < pointsDays; d++) {
            LocalDate date = pointStart.plusDays(d);
            BigDecimal t = new BigDecimal(d).divide(new BigDecimal(pointsDays - 1), MC); // 0..1

            // Smooth increasing curve + tiny wave
            BigDecimal curve = new BigDecimal("0.70").add(new BigDecimal("0.28").multiply(t, MC), MC);
            double wave = Math.sin(d / 3.5) * 0.004; // deterministic small oscillation
            BigDecimal portfolioValue = portfolioTotal.multiply(curve.add(new BigDecimal(wave, MC), MC), MC);

            double wave2 = Math.cos(d / 4.0) * 0.003;
            BigDecimal benchmarkValue = benchmarkTotal.multiply(
                    new BigDecimal("0.66").add(new BigDecimal("0.30").multiply(t, MC), MC)
                            .add(new BigDecimal(wave2, MC), MC),
                    MC
            );

            portfolioPoints.add(new PortfolioValuePoint(date, portfolioValue));
            benchmarkPoints.add(new BenchmarkValuePoint(date, benchmarkValue));
        }

        dashboardRepository.saveAllPortfolioValuePoints(portfolioPoints);
        dashboardRepository.saveAllBenchmarkValuePoints(benchmarkPoints);
    }
}

