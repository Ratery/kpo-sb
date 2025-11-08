package com.hse.finance.domain;

import java.math.BigDecimal;
import java.util.Objects;

public class BankAccount {
    private final String id;
    private String name;
    private BigDecimal balance;

    public BankAccount(String id, String name, BigDecimal balance) {
        this.id = Ids.requireId(id);
        setName(name);
        setBalance(balance);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Account name must be provided");
        }
        this.name = name.trim();
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        if (balance == null) {
            throw new IllegalArgumentException("Balance cannot be null");
        }
        this.balance = balance;
    }

    public void applyOperation(Operation operation) {
        Objects.requireNonNull(operation, "operation");
        BigDecimal amount = operation.getAmount();
        if (operation.getType() == OperationType.INCOME) {
            balance = balance.add(amount);
        } else {
            balance = balance.subtract(amount);
        }
    }

    public void reverseOperation(Operation operation) {
        Objects.requireNonNull(operation, "operation");
        BigDecimal amount = operation.getAmount();
        if (operation.getType() == OperationType.INCOME) {
            balance = balance.subtract(amount);
        } else {
            balance = balance.add(amount);
        }
    }
}
