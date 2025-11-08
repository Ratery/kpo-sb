package com.hse.finance.analytics;

import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;
import com.hse.finance.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsService {
    private final OperationRepository operationRepository;

    public AnalyticsService(OperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    public BigDecimal calculateNetIncome(LocalDate from, LocalDate to) {
        List<Operation> operations = operationRepository.findByPeriod(from, to);
        BigDecimal income = sumByType(operations, OperationType.INCOME);
        BigDecimal expense = sumByType(operations, OperationType.EXPENSE);
        return income.subtract(expense);
    }

    public Map<String, BigDecimal> groupAmountsByCategory(LocalDate from, LocalDate to, OperationType type) {
        return operationRepository.findByPeriod(from, to).stream()
                .filter(operation -> operation.getType() == type)
                .collect(Collectors.groupingBy(Operation::getCategoryId,
                        Collectors.reducing(BigDecimal.ZERO, Operation::getAmount, BigDecimal::add)));
    }

    public List<String> topCategories(LocalDate from, LocalDate to, int limit) {
        return groupAmountsByCategory(from, to, OperationType.EXPENSE).entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private BigDecimal sumByType(List<Operation> operations, OperationType type) {
        return operations.stream()
                .filter(operation -> operation.getType() == type)
                .map(Operation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
