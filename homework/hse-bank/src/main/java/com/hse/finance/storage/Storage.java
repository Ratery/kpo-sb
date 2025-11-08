package com.hse.finance.storage;

public interface Storage {
    FinanceData load();

    void save(FinanceData data);
}
