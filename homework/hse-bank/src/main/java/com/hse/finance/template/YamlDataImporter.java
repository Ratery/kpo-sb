package com.hse.finance.template;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.CategoryType;
import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;
import com.hse.finance.domain.Ids;
import com.hse.finance.storage.FinanceData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.context.annotation.Component;

@Component
public class YamlDataImporter extends DataImporter {
    @Override
    protected FinanceData parse(String content) {
        if (content.isBlank()) {
            return new FinanceData();
        }
        Map<String, List<Map<String, String>>> sections = parseSections(content);
        List<BankAccount> accounts = parseAccounts(sections.getOrDefault("accounts", List.of()));
        List<Category> categories = parseCategories(sections.getOrDefault("categories", List.of()));
        List<Operation> operations = parseOperations(sections.getOrDefault("operations", List.of()));
        return new FinanceData(accounts, categories, operations);
    }

    private List<BankAccount> parseAccounts(List<Map<String, String>> nodes) {
        List<BankAccount> accounts = new ArrayList<>(nodes.size());
        for (Map<String, String> node : nodes) {
            String id = Ids.requireId(require(node, "id"));
            String name = require(node, "name");
            BigDecimal balance = new BigDecimal(require(node, "balance"));
            accounts.add(new BankAccount(id, name, balance));
        }
        return accounts;
    }

    private List<Category> parseCategories(List<Map<String, String>> nodes) {
        List<Category> categories = new ArrayList<>(nodes.size());
        for (Map<String, String> node : nodes) {
            String id = Ids.requireId(require(node, "id"));
            CategoryType type = CategoryType.valueOf(require(node, "type").toUpperCase(Locale.ROOT));
            String name = require(node, "name");
            categories.add(new Category(id, type, name));
        }
        return categories;
    }

    private List<Operation> parseOperations(List<Map<String, String>> nodes) {
        List<Operation> operations = new ArrayList<>(nodes.size());
        for (Map<String, String> node : nodes) {
            OperationType type = OperationType.valueOf(require(node, "type").toUpperCase(Locale.ROOT));
            String accountId = Ids.requireId(require(node, "bankAccountId"));
            String categoryId = Ids.requireId(require(node, "categoryId"));
            BigDecimal amount = new BigDecimal(require(node, "amount"));
            LocalDate date = LocalDate.parse(require(node, "date"));
            String description = node.getOrDefault("description", "");
            String id = Ids.requireId(require(node, "id"));
            operations.add(new Operation(id, type, accountId, categoryId, amount, date, description));
        }
        return operations;
    }

    private Map<String, List<Map<String, String>>> parseSections(String content) {
        Map<String, List<Map<String, String>>> sections = new HashMap<>();
        String currentSection = null;
        Map<String, String> currentItem = null;
        for (String rawLine : content.split("\r?\n")) {
            String line = rawLine.stripTrailing();
            if (line.isEmpty()) {
                continue;
            }
            if (!Character.isWhitespace(line.charAt(0))) {
                if (!line.endsWith(":")) {
                    throw new IllegalStateException("Invalid YAML section header: " + line);
                }
                currentSection = line.substring(0, line.length() - 1);
                sections.computeIfAbsent(currentSection, ignored -> new ArrayList<>());
                currentItem = null;
                continue;
            }
            if (currentSection == null) {
                throw new IllegalStateException("YAML item encountered before section header");
            }
            String trimmed = line.trim();
            if (trimmed.startsWith("- ")) {
                currentItem = new HashMap<>();
                sections.get(currentSection).add(currentItem);
                String remainder = trimmed.substring(2).trim();
                if (!remainder.isEmpty()) {
                    putPair(currentItem, remainder);
                }
            } else if (currentItem != null) {
                putPair(currentItem, trimmed);
            } else {
                throw new IllegalStateException("YAML key/value outside of an item in section " + currentSection);
            }
        }
        return sections;
    }

    private void putPair(Map<String, String> target, String text) {
        int colonIndex = text.indexOf(':');
        if (colonIndex <= 0) {
            throw new IllegalStateException("Invalid YAML key/value: " + text);
        }
        String key = text.substring(0, colonIndex).trim();
        String value = text.substring(colonIndex + 1).trim();
        target.put(key, unquote(value));
    }

    private String unquote(String value) {
        if (value.isEmpty()) {
            return value;
        }
        if (value.startsWith("\"") && value.endsWith("\"")) {
            String inner = value.substring(1, value.length() - 1);
            return inner.replace("\\\"", "\"").replace("\\\\", "\\");
        }
        return value;
    }

    private String require(Map<String, String> map, String key) {
        String value = map.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing " + key + " in YAML operations");
        }
        return value;
    }
}
