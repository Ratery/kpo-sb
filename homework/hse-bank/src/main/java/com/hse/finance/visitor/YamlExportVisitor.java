package com.hse.finance.visitor;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.Operation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.context.annotation.Component;

@Component
public class YamlExportVisitor implements DataExportVisitor {
    private Path target;
    private final List<BankAccount> accounts = new ArrayList<>();
    private final List<Category> categories = new ArrayList<>();
    private final List<Operation> operations = new ArrayList<>();

    @Override
    public void start(Path path) {
        this.target = Objects.requireNonNull(path, "path");
        accounts.clear();
        categories.clear();
        operations.clear();
    }

    @Override
    public void visitBankAccount(BankAccount account) {
        accounts.add(account);
    }

    @Override
    public void visitCategory(Category category) {
        categories.add(category);
    }

    @Override
    public void visitOperation(Operation operation) {
        operations.add(operation);
    }

    @Override
    public void finish() {
        if (target == null) {
            throw new IllegalStateException("export target is not set");
        }
        StringBuilder builder = new StringBuilder();
        appendAccounts(builder);
        appendCategories(builder);
        appendOperations(builder);
        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.writeString(target, builder.toString());
        } catch (IOException e) {
            throw new IllegalStateException("Failed to export YAML", e);
        } finally {
            target = null;
            accounts.clear();
            categories.clear();
            operations.clear();
        }
    }

    private void appendAccounts(StringBuilder builder) {
        builder.append("accounts:\n");
        for (BankAccount account : accounts) {
            builder.append("  - id: ").append(account.getId()).append('\n');
            builder.append("    name: ").append(quote(account.getName())).append('\n');
            builder.append("    balance: ").append(account.getBalance()).append('\n');
        }
    }

    private void appendCategories(StringBuilder builder) {
        builder.append("categories:\n");
        for (Category category : categories) {
            builder.append("  - id: ").append(category.getId()).append('\n');
            builder.append("    name: ").append(quote(category.getName())).append('\n');
            builder.append("    type: ").append(category.getType().name()).append('\n');
        }
    }

    private void appendOperations(StringBuilder builder) {
        builder.append("operations:\n");
        for (Operation operation : operations) {
            builder.append("  - id: ").append(operation.getId()).append('\n');
            builder.append("    type: ").append(operation.getType().name()).append('\n');
            builder.append("    bankAccountId: ").append(operation.getBankAccountId()).append('\n');
            builder.append("    categoryId: ").append(operation.getCategoryId()).append('\n');
            builder.append("    amount: ").append(operation.getAmount()).append('\n');
            builder.append("    date: ").append(operation.getDate()).append('\n');
            builder.append("    description: ").append(quote(operation.getDescription())).append('\n');
        }
    }

    private String quote(String value) {
        if (value == null || value.isEmpty()) {
            return "\"\"";
        }
        String escaped = value.replace("\\", "\\\\").replace("\"", "\\\"");
        return '"' + escaped + '"';
    }
}
