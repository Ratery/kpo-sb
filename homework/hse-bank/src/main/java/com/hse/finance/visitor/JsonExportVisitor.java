package com.hse.finance.visitor;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.Operation;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.context.annotation.Component;

@Component
public class JsonExportVisitor implements DataExportVisitor {
    private Path target;
    private List<Map<String, Object>> accounts;
    private List<Map<String, Object>> categories;
    private List<Map<String, Object>> operations;

    @Override
    public void start(Path path) {
        this.target = Objects.requireNonNull(path, "path");
        this.accounts = new ArrayList<>();
        this.categories = new ArrayList<>();
        this.operations = new ArrayList<>();
    }

    @Override
    public void visitBankAccount(BankAccount account) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", account.getId());
        map.put("name", account.getName());
        map.put("balance", account.getBalance());
        accounts.add(map);
    }

    @Override
    public void visitCategory(Category category) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", category.getId());
        map.put("name", category.getName());
        map.put("type", category.getType().name());
        categories.add(map);
    }

    @Override
    public void visitOperation(Operation operation) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", operation.getId());
        map.put("type", operation.getType().name());
        map.put("bankAccountId", operation.getBankAccountId());
        map.put("categoryId", operation.getCategoryId());
        map.put("amount", operation.getAmount());
        map.put("date", operation.getDate().toString());
        map.put("description", operation.getDescription());
        operations.add(map);
    }

    @Override
    public void finish() {
        if (target == null) {
            throw new IllegalStateException("export target is not set");
        }
        try {
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("accounts", accounts);
            root.put("categories", categories);
            root.put("operations", operations);
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.writeString(target, writeJson(root));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to export JSON", e);
        } finally {
            target = null;
            accounts = null;
            categories = null;
            operations = null;
        }
    }

    private static String writeJson(Object value) {
        JsonWriter writer = new JsonWriter();
        writer.writeValue(value);
        return writer.builder.toString();
    }

    private static final class JsonWriter {
        private final StringBuilder builder = new StringBuilder();

        void writeValue(Object value) {
            if (value == null) {
                builder.append("null");
            } else if (value instanceof String string) {
                writeString(string);
            } else if (value instanceof Number || value instanceof Boolean) {
                builder.append(value.toString());
            } else if (value instanceof Map<?, ?> map) {
                writeObject(map);
            } else if (value instanceof Iterable<?> iterable) {
                writeArray(iterable.iterator());
            } else if (value != null && value.getClass().isArray()) {
                writeArray(new ArrayIterator(value));
            } else {
                writeString(value.toString());
            }
        }

        private void writeObject(Map<?, ?> map) {
            builder.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                writeString(String.valueOf(entry.getKey()));
                builder.append(':');
                writeValue(entry.getValue());
            }
            builder.append('}');
        }

        private void writeArray(Iterator<?> iterator) {
            builder.append('[');
            boolean first = true;
            while (iterator.hasNext()) {
                if (!first) {
                    builder.append(',');
                }
                first = false;
                writeValue(iterator.next());
            }
            builder.append(']');
        }

        private void writeString(String value) {
            builder.append('"');
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                switch (ch) {
                    case '"' -> builder.append("\\\"");
                    case '\\' -> builder.append("\\\\");
                    case '\b' -> builder.append("\\b");
                    case '\f' -> builder.append("\\f");
                    case '\n' -> builder.append("\\n");
                    case '\r' -> builder.append("\\r");
                    case '\t' -> builder.append("\\t");
                    default -> {
                        if (ch < 0x20) {
                            builder.append(String.format("\\u%04x", (int) ch));
                        } else {
                            builder.append(ch);
                        }
                    }
                }
            }
            builder.append('"');
        }

        private static final class ArrayIterator implements Iterator<Object> {
            private final Object array;
            private final int length;
            private int index;

            ArrayIterator(Object array) {
                this.array = array;
                this.length = java.lang.reflect.Array.getLength(array);
            }

            @Override
            public boolean hasNext() {
                return index < length;
            }

            @Override
            public Object next() {
                return java.lang.reflect.Array.get(array, index++);
            }
        }
    }
}
