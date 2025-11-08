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
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Component;

@Component
public class JsonDataImporter extends DataImporter {
    @Override
    protected FinanceData parse(String content) {
        if (content.isBlank()) {
            return new FinanceData();
        }
        Object parsed = JsonParser.parse(content);
        if (!(parsed instanceof Map<?, ?> root)) {
            throw new IllegalStateException("JSON импорт должен содержать объект с данными");
        }
        List<BankAccount> accounts = parseAccounts(root.get("accounts"));
        List<Category> categories = parseCategories(root.get("categories"));
        List<Operation> operations = parseOperations(root.get("operations"));
        return new FinanceData(accounts, categories, operations);
    }

    private List<BankAccount> parseAccounts(Object value) {
        List<?> nodes = asList(value);
        List<BankAccount> accounts = new ArrayList<>(nodes.size());
        for (Object node : nodes) {
            Map<?, ?> map = asMap(node, "account");
            String id = Ids.requireId(asString(map.get("id"), "account id"));
            String name = asString(map.get("name"), "account name");
            BigDecimal balance = toBigDecimal(map.get("balance"), "account balance");
            accounts.add(new BankAccount(id, name, balance));
        }
        return accounts;
    }

    private List<Category> parseCategories(Object value) {
        List<?> nodes = asList(value);
        List<Category> categories = new ArrayList<>(nodes.size());
        for (Object node : nodes) {
            Map<?, ?> map = asMap(node, "category");
            String id = Ids.requireId(asString(map.get("id"), "category id"));
            CategoryType type = CategoryType.valueOf(asString(map.get("type"), "category type").toUpperCase());
            String name = asString(map.get("name"), "category name");
            categories.add(new Category(id, type, name));
        }
        return categories;
    }

    private List<Operation> parseOperations(Object value) {
        List<?> nodes = asList(value);
        List<Operation> operations = new ArrayList<>(nodes.size());
        for (Object node : nodes) {
            Map<?, ?> map = asMap(node, "operation");
            String id = Ids.requireId(asString(map.get("id"), "operation id"));
            OperationType type = OperationType.valueOf(asString(map.get("type"), "operation type").toUpperCase());
            String accountId = Ids.requireId(asString(map.get("bankAccountId"), "operation bankAccountId"));
            String categoryId = Ids.requireId(asString(map.get("categoryId"), "operation categoryId"));
            BigDecimal amount = toBigDecimal(map.get("amount"), "operation amount");
            LocalDate date = LocalDate.parse(asString(map.get("date"), "operation date"));
            String description = map.get("description") == null ? "" : map.get("description").toString();
            operations.add(new Operation(id, type, accountId, categoryId, amount, date, description));
        }
        return operations;
    }

    private List<?> asList(Object value) {
        if (value == null) {
            return List.of();
        }
        if (value instanceof List<?> list) {
            return list;
        }
        throw new IllegalStateException("Ожидался JSON-массив, получено " + value.getClass().getSimpleName());
    }

    private Map<?, ?> asMap(Object value, String entity) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new IllegalStateException("Ожидался JSON-объект для " + entity);
    }

    private String asString(Object value, String field) {
        if (value == null) {
            throw new IllegalStateException("Отсутствует поле " + field + " в JSON данных");
        }
        return value.toString();
    }

    private BigDecimal toBigDecimal(Object value, String field) {
        String asString = asString(value, field);
        try {
            return new BigDecimal(asString);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Некорректное числовое значение в поле " + field + ": " + asString, e);
        }
    }
}
