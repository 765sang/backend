package com.s.backend.service;

import com.s.backend.api.dto.*;
import com.s.backend.domain.*;
import com.s.backend.domain.repository.DashboardDataRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PortfolioService {
    private final DashboardDataRepository dashboardRepository;

    private static final MathContext MC = new MathContext(18, RoundingMode.HALF_UP);
    private static final int DEFAULT_HOLDINGS_LIMIT = 10;

    public PortfolioService(DashboardDataRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    @Transactional(readOnly = true)
    public PortfolioSummaryResponseDTO getSummary() {
        HoldingsResult holdings = calculateHoldings();
        BigDecimal unrealizedGain = holdings.unrealizedGain;
        BigDecimal realizedGain = holdings.realizedGain;
        BigDecimal totalGain = realizedGain.add(unrealizedGain, MC);
        return new PortfolioSummaryResponseDTO(holdings.totalValue, unrealizedGain, realizedGain, totalGain);
    }

    @Transactional(readOnly = true)
    public List<PortfolioPerformancePointDTO> getPerformancePoints() {
        return dashboardRepository.findAllPortfolioValuePointsAsc().stream()
                .map(p -> new PortfolioPerformancePointDTO(p.getDate(), p.getPortfolioValue()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HoldingPerformanceDTO> getHoldings() {
        HoldingsResult holdings = calculateHoldings();
        return holdings.holdingsBySymbol.values().stream()
                .sorted(Comparator.comparing(HoldingLine::value).reversed())
                .limit(DEFAULT_HOLDINGS_LIMIT)
                .map(h -> new HoldingPerformanceDTO(
                        h.symbol,
                        h.value,
                        h.unrealizedGain,
                        h.realizedGain,
                        h.changePercent
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public RiskAssessmentDTO getRiskAssessment() {
        List<PortfolioValuePoint> portfolioPoints = dashboardRepository.findAllPortfolioValuePointsAsc();
        List<BenchmarkValuePoint> benchmarkPoints = dashboardRepository.findAllBenchmarkValuePointsAsc();
        if (portfolioPoints.isEmpty() || benchmarkPoints.isEmpty()) {
            return new RiskAssessmentDTO(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, "No data yet.");
        }

        Map<LocalDate, BigDecimal> benchmarkByDate = new HashMap<>();
        for (BenchmarkValuePoint b : benchmarkPoints) {
            benchmarkByDate.put(b.getDate(), b.getBenchmarkValue());
        }

        List<BigDecimal> portfolioReturns = new ArrayList<>();
        List<BigDecimal> benchmarkReturns = new ArrayList<>();

        PortfolioValuePoint prevPortfolio = null;
        for (PortfolioValuePoint p : portfolioPoints) {
            BigDecimal bench = benchmarkByDate.get(p.getDate());
            if (bench == null) continue;
            if (prevPortfolio == null) {
                prevPortfolio = p;
                continue;
            }

            BigDecimal prevPortfolioValue = prevPortfolio.getPortfolioValue();
            BigDecimal prevBenchmarkValue = benchmarkByDate.get(prevPortfolio.getDate());
            if (prevPortfolioValue == null || prevBenchmarkValue == null) {
                prevPortfolio = p;
                continue;
            }
            if (prevPortfolioValue.compareTo(BigDecimal.ZERO) == 0 || prevBenchmarkValue.compareTo(BigDecimal.ZERO) == 0) {
                prevPortfolio = p;
                continue;
            }

            BigDecimal pr = p.getPortfolioValue().subtract(prevPortfolioValue, MC).divide(prevPortfolioValue, MC);
            BigDecimal br = bench.subtract(prevBenchmarkValue, MC).divide(prevBenchmarkValue, MC);

            portfolioReturns.add(pr);
            benchmarkReturns.add(br);

            prevPortfolio = p;
        }

        if (portfolioReturns.size() < 2) {
            return new RiskAssessmentDTO(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, "Not enough return history.");
        }

        BigDecimal beta = computeBeta(portfolioReturns, benchmarkReturns);
        BigDecimal volatilityAnnualized = computeVolatilityAnnualized(portfolioReturns);
        BigDecimal sharpe = computeSharpeAnnualized(portfolioReturns);
        BigDecimal sortino = computeSortinoAnnualized(portfolioReturns);
        String summary = buildRiskSummary(beta, sharpe, sortino, volatilityAnnualized);
        return new RiskAssessmentDTO(beta, volatilityAnnualized, sharpe, sortino, summary);
    }

    @Transactional
    public void addTransaction(TransactionRequestDTO request) {
        validateRequest(request);

        BigDecimal oldTotal = calculateHoldings().totalValue;

        // Ensure quote exists for symbol (if missing, seed it from request price)
        String symbol = request.getSymbol().trim().toUpperCase(Locale.ROOT);
        dashboardRepository.findQuoteBySymbol(symbol).orElseGet(() -> {
            MarketQuote q = new MarketQuote(symbol, request.getPrice(), LocalDateTime.now());
            return dashboardRepository.saveMarketQuote(q);
        });

        PortfolioTransaction tx = new PortfolioTransaction(
                request.getExecutedAt(),
                symbol,
                request.getSide(),
                request.getQuantity(),
                request.getPrice(),
                request.getCommission() == null ? BigDecimal.ZERO : request.getCommission()
        );

        dashboardRepository.saveTransaction(tx);

        BigDecimal newTotal = calculateHoldings().totalValue;
        if (oldTotal.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }

        BigDecimal ratio = newTotal.divide(oldTotal, MC);
        List<PortfolioValuePoint> points = dashboardRepository.findAllPortfolioValuePointsAsc();
        for (PortfolioValuePoint p : points) {
            p.setPortfolioValue(p.getPortfolioValue().multiply(ratio, MC));
        }
        dashboardRepository.flush();
    }

    private void validateRequest(TransactionRequestDTO request) {
        if (request == null) throw new IllegalArgumentException("Request is required.");
        if (request.getExecutedAt() == null) throw new IllegalArgumentException("executedAt is required.");
        if (request.getSymbol() == null || request.getSymbol().trim().isEmpty()) throw new IllegalArgumentException("symbol is required.");
        if (request.getSide() == null) throw new IllegalArgumentException("side is required.");
        if (request.getQuantity() == null || request.getQuantity().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("quantity must be > 0.");
        if (request.getPrice() == null || request.getPrice().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("price must be > 0.");
    }

    private HoldingsResult calculateHoldings() {
        List<PortfolioTransaction> txs = dashboardRepository.findAllTransactions();
        Map<String, List<PortfolioTransaction>> txBySymbol = new HashMap<>();
        for (PortfolioTransaction tx : txs) {
            txBySymbol.computeIfAbsent(tx.getSymbol().toUpperCase(Locale.ROOT), k -> new ArrayList<>()).add(tx);
        }
        // Ensure we compute even symbols without transactions, based on quotes
        List<MarketQuote> quotes = dashboardRepository.findAllQuotes();
        Map<String, BigDecimal> priceBySymbol = new HashMap<>();
        for (MarketQuote q : quotes) {
            String sym = q.getSymbol().toUpperCase(Locale.ROOT);
            txBySymbol.putIfAbsent(sym, new ArrayList<>());
            priceBySymbol.put(sym, q.getCurrentPrice());
        }

        Map<String, HoldingLine> holdingsBySymbol = new HashMap<>();
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal unrealizedGainSum = BigDecimal.ZERO;
        BigDecimal realizedGainSum = BigDecimal.ZERO;

        for (Map.Entry<String, List<PortfolioTransaction>> e : txBySymbol.entrySet()) {
            String symbol = e.getKey();
            List<PortfolioTransaction> symbolTxs = e.getValue();
            symbolTxs.sort(Comparator.comparing(PortfolioTransaction::getExecutedAt));

            BigDecimal currentPrice = priceBySymbol.getOrDefault(symbol, BigDecimal.ZERO);

            BigDecimal qty = BigDecimal.ZERO;
            BigDecimal cost = BigDecimal.ZERO; // remaining cost basis
            BigDecimal realized = BigDecimal.ZERO;

            for (PortfolioTransaction tx : symbolTxs) {
                BigDecimal q = tx.getQuantity();
                BigDecimal p = tx.getPrice();

                if (tx.getSide() == TransactionSide.BUY) {
                    qty = qty.add(q, MC);
                    cost = cost.add(q.multiply(p, MC), MC).add(tx.getCommission() == null ? BigDecimal.ZERO : tx.getCommission(), MC);
                } else {
                    if (qty.compareTo(BigDecimal.ZERO) <= 0) continue;
                    BigDecimal sellQty = q.min(qty);
                    BigDecimal avgCost = cost.divide(qty, MC);
                    realized = realized.add(sellQty.multiply(p.subtract(avgCost, MC), MC), MC);

                    qty = qty.subtract(sellQty, MC);
                    cost = cost.subtract(sellQty.multiply(avgCost, MC), MC);
                    if (qty.compareTo(BigDecimal.ZERO) == 0) {
                        cost = BigDecimal.ZERO;
                    }
                }
            }

            BigDecimal value = qty.multiply(currentPrice, MC);
            BigDecimal avgCostRemaining = qty.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : cost.divide(qty, MC);
            BigDecimal unrealized = qty.multiply(currentPrice.subtract(avgCostRemaining, MC), MC);

            BigDecimal changePercent;
            if (cost.compareTo(BigDecimal.ZERO) == 0) {
                changePercent = BigDecimal.ZERO;
            } else {
                changePercent = value.subtract(cost, MC).divide(cost, MC).multiply(new BigDecimal("100"), MC);
            }

            HoldingLine line = new HoldingLine(symbol, value, unrealized, realized, changePercent);
            holdingsBySymbol.put(symbol, line);

            totalValue = totalValue.add(value, MC);
            unrealizedGainSum = unrealizedGainSum.add(unrealized, MC);
            realizedGainSum = realizedGainSum.add(realized, MC);
        }

        return new HoldingsResult(totalValue, unrealizedGainSum, realizedGainSum, holdingsBySymbol);
    }

    private BigDecimal computeVolatilityAnnualized(List<BigDecimal> returns) {
        BigDecimal mean = mean(returns);
        BigDecimal variance = BigDecimal.ZERO;
        for (BigDecimal r : returns) {
            BigDecimal d = r.subtract(mean, MC);
            variance = variance.add(d.multiply(d, MC), MC);
        }
        variance = variance.divide(new BigDecimal(returns.size()), MC);
        BigDecimal stdev = sqrt(variance);
        return stdev.multiply(sqrt(new BigDecimal("252")), MC);
    }

    private BigDecimal computeSharpeAnnualized(List<BigDecimal> returns) {
        BigDecimal mean = mean(returns);
        BigDecimal variance = BigDecimal.ZERO;
        for (BigDecimal r : returns) {
            BigDecimal d = r.subtract(mean, MC);
            variance = variance.add(d.multiply(d, MC), MC);
        }
        variance = variance.divide(new BigDecimal(returns.size()), MC);
        BigDecimal stdev = sqrt(variance);
        if (stdev.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return mean.divide(stdev, MC).multiply(sqrt(new BigDecimal("252")), MC);
    }

    private BigDecimal computeSortinoAnnualized(List<BigDecimal> returns) {
        BigDecimal mean = mean(returns);

        BigDecimal sumSq = BigDecimal.ZERO;
        int n = 0;
        for (BigDecimal r : returns) {
            if (r.compareTo(BigDecimal.ZERO) < 0) {
                sumSq = sumSq.add(r.multiply(r, MC), MC);
                n++;
            }
        }
        if (n == 0) return BigDecimal.ZERO;

        // Downside deviation (no risk-free rate adjustment for simplicity)
        BigDecimal downsideVar = sumSq.divide(new BigDecimal(n), MC);
        BigDecimal downsideDev = sqrt(downsideVar);
        if (downsideDev.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        return mean.divide(downsideDev, MC).multiply(sqrt(new BigDecimal("252")), MC);
    }

    private BigDecimal computeBeta(List<BigDecimal> portfolioReturns, List<BigDecimal> benchmarkReturns) {
        int n = Math.min(portfolioReturns.size(), benchmarkReturns.size());
        if (n < 2) return BigDecimal.ZERO;
        List<BigDecimal> pr = portfolioReturns.subList(0, n);
        List<BigDecimal> br = benchmarkReturns.subList(0, n);

        BigDecimal meanP = mean(pr);
        BigDecimal meanB = mean(br);

        BigDecimal cov = BigDecimal.ZERO;
        BigDecimal varB = BigDecimal.ZERO;
        for (int i = 0; i < n; i++) {
            BigDecimal dp = pr.get(i).subtract(meanP, MC);
            BigDecimal db = br.get(i).subtract(meanB, MC);
            cov = cov.add(dp.multiply(db, MC), MC);
            varB = varB.add(db.multiply(db, MC), MC);
        }

        if (varB.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        // Population covariance/variance (divide by n)
        cov = cov.divide(new BigDecimal(n), MC);
        varB = varB.divide(new BigDecimal(n), MC);
        return cov.divide(varB, MC);
    }

    private String buildRiskSummary(BigDecimal beta, BigDecimal sharpe, BigDecimal sortino, BigDecimal volatility) {
        StringBuilder sb = new StringBuilder();
        if (beta.compareTo(new BigDecimal("1")) > 0) {
            sb.append("Your portfolio is more sensitive to market movements (beta > 1). ");
        } else {
            sb.append("Your portfolio has relatively balanced market exposure (beta <= 1). ");
        }

        if (sharpe.compareTo(new BigDecimal("1")) >= 0) {
            sb.append("Risk-adjusted returns look strong (Sharpe >= 1). ");
        } else {
            sb.append("Risk-adjusted returns may need improvement (Sharpe < 1). ");
        }

        if (sortino.compareTo(new BigDecimal("1")) >= 0) {
            sb.append("Downside resilience looks good (Sortino >= 1). ");
        } else {
            sb.append("Downside risk may be elevated (Sortino < 1). ");
        }

        if (volatility != null && volatility.compareTo(BigDecimal.ZERO) > 0) {
            sb.append("Annualized volatility is approximately ").append(volatility).append(". ");
        }

        String s = sb.toString().trim();
        return s.isEmpty() ? "Risk is calculated from stored portfolio and benchmark history." : s;
    }

    private BigDecimal mean(List<BigDecimal> values) {
        if (values.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal v : values) {
            sum = sum.add(v, MC);
        }
        return sum.divide(new BigDecimal(values.size()), MC);
    }

    private BigDecimal sqrt(BigDecimal x) {
        if (x.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Cannot sqrt negative number");
        }
        if (x.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;

        BigDecimal g = new BigDecimal(Math.sqrt(x.doubleValue()), MC);
        for (int i = 0; i < 20; i++) {
            g = g.add(x.divide(g, MC), MC).divide(new BigDecimal("2"), MC);
        }
        return g;
    }

    private record HoldingLine(String symbol, BigDecimal value, BigDecimal unrealizedGain, BigDecimal realizedGain, BigDecimal changePercent) {
    }

    private record HoldingsResult(BigDecimal totalValue, BigDecimal unrealizedGain, BigDecimal realizedGain, Map<String, HoldingLine> holdingsBySymbol) {
    }
}

