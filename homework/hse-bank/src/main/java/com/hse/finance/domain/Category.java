package com.hse.finance.domain;

import java.util.Objects;

public class Category {
    private final String id;
    private final CategoryType type;
    private String name;

    public Category(String id, CategoryType type, String name) {
        this.id = Ids.requireId(id);
        this.type = Objects.requireNonNull(type, "type");
        setName(name);
    }

    public String getId() {
        return id;
    }

    public CategoryType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name must be provided");
        }
        this.name = name.trim();
    }
}
