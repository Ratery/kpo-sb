package com.hse.finance.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Operation {
    private final String id;
    private final OperationType type;
    private final String bankAccountId;
    private final String categoryId;
    private final LocalDate date;
    private final BigDecimal amount;
    private final String description;

    public Operation(String id,
                     OperationType type,
                     String bankAccountId,
                     String categoryId,
                     BigDecimal amount,
                     LocalDate date,
                     String description) {
        this.id = Ids.requireId(id);
        this.type = Objects.requireNonNull(type, "type");
        this.bankAccountId = Ids.requireId(bankAccountId);
        this.categoryId = Ids.requireId(categoryId);
        this.date = Objects.requireNonNull(date, "date");
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
        this.description = description == null ? "" : description.trim();
    }

    public String getId() {
        return id;
    }

    public OperationType getType() {
        return type;
    }

    public String getBankAccountId() {
        return bankAccountId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }
}
