package com.hse.finance.repository;

import com.hse.finance.domain.Category;

public class InMemoryCategoryRepository extends InMemoryRepository<Category> implements CategoryRepository {
    public InMemoryCategoryRepository() {
        super(Category::getId);
    }
}
