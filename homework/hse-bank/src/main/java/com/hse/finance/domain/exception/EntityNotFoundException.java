package com.hse.finance.domain.exception;

public class EntityNotFoundException extends FinanceException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
