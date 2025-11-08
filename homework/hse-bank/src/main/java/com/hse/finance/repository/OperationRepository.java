package com.hse.finance.repository;

import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;

import java.time.LocalDate;
import java.util.List;

public interface OperationRepository extends Repository<Operation> {
    List<Operation> findByAccount(String accountId);

    List<Operation> findByPeriod(LocalDate from, LocalDate to);

    List<Operation> findByCategory(String categoryId);

    List<Operation> findByType(OperationType type);
}
