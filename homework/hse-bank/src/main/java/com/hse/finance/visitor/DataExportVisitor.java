package com.hse.finance.visitor;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.Operation;

import java.nio.file.Path;

public interface DataExportVisitor {
    void start(Path path);

    void visitBankAccount(BankAccount account);

    void visitCategory(Category category);

    void visitOperation(Operation operation);

    void finish();
}
