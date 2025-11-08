package com.hse.finance.factory;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.CategoryType;
import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;
import com.hse.finance.domain.exception.ValidationException;
import org.springframework.context.annotation.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Component
public class FinanceEntityFactory {

    public BankAccount createBankAccount(String name, BigDecimal initialBalance) {
        if (initialBalance == null || initialBalance.signum() < 0) {
            throw new ValidationException("Initial balance must be non-negative");
        }
        return new BankAccount(newId(), name, initialBalance);
    }

    public Category createCategory(String name, CategoryType type) {
        return new Category(newId(), type, name);
    }

    public Operation createOperation(OperationType type,
                                      BankAccount account,
                                      Category category,
                                      BigDecimal amount,
                                      LocalDate date,
                                      String description) {
        if (account == null) {
            throw new ValidationException("Operation requires a bank account");
        }
        if (category == null) {
            throw new ValidationException("Operation requires a category");
        }
        if (!matches(type, category.getType())) {
            throw new ValidationException("Operation type must match category type");
        }
        if (date == null) {
            throw new ValidationException("Operation date must be provided");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("Operation amount must be positive");
        }
        return new Operation(newId(), type, account.getId(), category.getId(), amount, date, description);
    }

    private boolean matches(OperationType operationType, CategoryType categoryType) {
        return (operationType == OperationType.INCOME && categoryType == CategoryType.INCOME)
                || (operationType == OperationType.EXPENSE && categoryType == CategoryType.EXPENSE);
    }

    private String newId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
