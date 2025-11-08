package com.hse.finance.proxy;

import com.hse.finance.storage.FinanceData;
import com.hse.finance.storage.Storage;

import java.util.Objects;

public class CachedStorageProxy implements Storage {
    private final Storage delegate;
    private FinanceData cache;

    public CachedStorageProxy(Storage delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
    }

    @Override
    public synchronized FinanceData load() {
        if (cache == null) {
            cache = delegate.load();
        }
        return cache;
    }

    @Override
    public synchronized void save(FinanceData data) {
        cache = data;
        delegate.save(data);
    }
}
