package com.hse.finance.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class InMemoryRepository<T> implements Repository<T> {
    private final Map<String, T> storage = new ConcurrentHashMap<>();
    private final Function<T, String> idExtractor;

    public InMemoryRepository(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public void save(T entity) {
        storage.put(idExtractor.apply(entity), entity);
    }

    @Override
    public Optional<T> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(storage.values()));
    }

    @Override
    public void delete(String id) {
        storage.remove(id);
    }

    @Override
    public void replaceAll(List<T> entities) {
        storage.clear();
        for (T entity : entities) {
            save(entity);
        }
    }
}
