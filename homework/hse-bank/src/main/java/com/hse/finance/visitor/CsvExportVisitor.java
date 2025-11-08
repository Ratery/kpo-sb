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
public class CsvExportVisitor implements DataExportVisitor {
    private final List<String> lines = new ArrayList<>();
    private Path target;

    @Override
    public void start(Path path) {
        this.target = Objects.requireNonNull(path, "path");
        lines.clear();
        lines.add("id,type,bankAccountId,categoryId,amount,date,description");
    }

    @Override
    public void visitBankAccount(BankAccount account) {
        // CSV экспортирует только операции, поэтому данные счетов пропускаются.
    }

    @Override
    public void visitCategory(Category category) {
        // CSV экспортирует только операции, поэтому данные категорий пропускаются.
    }

    @Override
    public void visitOperation(Operation operation) {
        lines.add(String.join(",",
                operation.getId(),
                operation.getType().name(),
                operation.getBankAccountId(),
                operation.getCategoryId(),
                operation.getAmount().toString(),
                operation.getDate().toString(),
                escape(operation.getDescription())
        ));
    }

    @Override
    public void finish() {
        if (target == null) {
            throw new IllegalStateException("export target is not set");
        }
        try {
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.write(target, lines);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to export CSV", e);
        } finally {
            target = null;
            lines.clear();
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }
}
