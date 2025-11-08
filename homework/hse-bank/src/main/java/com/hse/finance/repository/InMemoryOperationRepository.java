package com.hse.finance.repository;

import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class InMemoryOperationRepository extends InMemoryRepository<Operation> implements OperationRepository {
    public InMemoryOperationRepository() {
        super(Operation::getId);
    }

    @Override
    public List<Operation> findByAccount(String accountId) {
        return findAll().stream()
                .filter(operation -> operation.getBankAccountId().equals(accountId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Operation> findByPeriod(LocalDate from, LocalDate to) {
        return findAll().stream()
                .filter(operation -> !operation.getDate().isBefore(from) && !operation.getDate().isAfter(to))
                .collect(Collectors.toList());
    }

    @Override
    public List<Operation> findByCategory(String categoryId) {
        return findAll().stream()
                .filter(operation -> operation.getCategoryId().equals(categoryId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Operation> findByType(OperationType type) {
        return findAll().stream()
                .filter(operation -> operation.getType() == type)
                .collect(Collectors.toList());
    }
}
