package com.hse.finance.template;

import com.hse.finance.storage.FinanceData;

import java.nio.file.Path;

public abstract class DataImporter {
    public final FinanceData importFile(Path path) {
        String content = readFile(path);
        return parse(content);
    }

    protected String readFile(Path path) {
        try {
            return java.nio.file.Files.readString(path);
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Failed to read file", e);
        }
    }

    protected abstract FinanceData parse(String content);
}
