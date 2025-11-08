package com.hse.finance.facade;

import com.hse.finance.analytics.AnalyticsService;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.OperationType;
import org.springframework.context.annotation.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AnalyticsFacade {
    private final AnalyticsService analyticsService;
    private final CategoryFacade categoryFacade;

    public AnalyticsFacade(AnalyticsService analyticsService, CategoryFacade categoryFacade) {
        this.analyticsService = analyticsService;
        this.categoryFacade = categoryFacade;
    }

    public BigDecimal netIncome(LocalDate from, LocalDate to) {
        return analyticsService.calculateNetIncome(from, to);
    }

    public Map<String, BigDecimal> groupByCategory(LocalDate from, LocalDate to, OperationType type) {
        Map<String, BigDecimal> grouped = analyticsService.groupAmountsByCategory(from, to, type);
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        grouped.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .forEach(entry -> {
                    Category category = categoryFacade.getCategory(entry.getKey());
                    result.put(category.getName(), entry.getValue());
                });
        return result;
    }
}
