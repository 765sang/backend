package com.s.backend.domain.repository;

import com.s.backend.domain.*;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Repository
public class DashboardDataRepository {
    private final EntityManager em;

    public DashboardDataRepository(EntityManager em) {
        this.em = em;
    }

    public long countPortfolioValuePoints() {
        return (Long) em.createQuery("select count(p) from PortfolioValuePoint p")
                .getSingleResult();
    }

    public List<PortfolioTransaction> findAllTransactions() {
        return em.createQuery("select t from PortfolioTransaction t", PortfolioTransaction.class)
                .getResultList();
    }

    public List<MarketQuote> findAllQuotes() {
        return em.createQuery("select q from MarketQuote q", MarketQuote.class)
                .getResultList();
    }

    public Optional<MarketQuote> findQuoteBySymbol(String symbol) {
        if (symbol == null || symbol.isBlank()) return Optional.empty();
        String key = symbol.trim().toUpperCase(Locale.ROOT);
        return Optional.ofNullable(em.find(MarketQuote.class, key));
    }

    public MarketQuote saveMarketQuote(MarketQuote quote) {
        if (quote == null) throw new IllegalArgumentException("quote is required");
        quote.setSymbol(quote.getSymbol().trim().toUpperCase(Locale.ROOT));
        return em.merge(quote);
    }

    public PortfolioTransaction saveTransaction(PortfolioTransaction tx) {
        if (tx == null) throw new IllegalArgumentException("transaction is required");
        tx.setSymbol(tx.getSymbol().trim().toUpperCase(Locale.ROOT));
        return em.merge(tx);
    }

    public void saveAllTransactions(List<PortfolioTransaction> txs) {
        if (txs == null) return;
        for (PortfolioTransaction tx : txs) {
            saveTransaction(tx);
        }
    }

    public void saveAllMarketQuotes(List<MarketQuote> quotes) {
        if (quotes == null) return;
        for (MarketQuote q : quotes) {
            saveMarketQuote(q);
        }
    }

    public List<PortfolioValuePoint> findAllPortfolioValuePointsAsc() {
        return em.createQuery(
                        "select p from PortfolioValuePoint p order by p.date asc",
                        PortfolioValuePoint.class
                )
                .getResultList();
    }

    public List<BenchmarkValuePoint> findAllBenchmarkValuePointsAsc() {
        return em.createQuery(
                        "select b from BenchmarkValuePoint b order by b.date asc",
                        BenchmarkValuePoint.class
                )
                .getResultList();
    }

    public void saveAllPortfolioValuePoints(List<PortfolioValuePoint> points) {
        if (points == null) return;
        for (PortfolioValuePoint p : points) {
            em.merge(p);
        }
    }

    public void saveAllBenchmarkValuePoints(List<BenchmarkValuePoint> points) {
        if (points == null) return;
        for (BenchmarkValuePoint p : points) {
            em.merge(p);
        }
    }

    public void flush() {
        em.flush();
    }
}

