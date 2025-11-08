package com.hse.finance.facade;

import com.hse.finance.domain.Category;
import com.hse.finance.domain.CategoryType;
import com.hse.finance.domain.exception.EntityNotFoundException;
import com.hse.finance.factory.FinanceEntityFactory;
import com.hse.finance.repository.CategoryRepository;
import org.springframework.context.annotation.Component;

import java.util.List;

@Component
public class CategoryFacade {
    private final CategoryRepository repository;
    private final FinanceEntityFactory factory;

    public CategoryFacade(CategoryRepository repository, FinanceEntityFactory factory) {
        this.repository = repository;
        this.factory = factory;
    }

    public Category createCategory(String name, CategoryType type) {
        Category category = factory.createCategory(name, type);
        repository.save(category);
        return category;
    }

    public List<Category> listCategories() {
        return repository.findAll();
    }

    public Category renameCategory(String id, String name) {
        Category category = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
        category.setName(name);
        repository.save(category);
        return category;
    }

    public Category getCategory(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Category not found"));
    }

    public void deleteCategory(String id) {
        repository.delete(id);
    }
}
