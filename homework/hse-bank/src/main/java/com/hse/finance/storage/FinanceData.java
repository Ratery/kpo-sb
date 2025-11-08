package com.hse.finance.storage;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.Operation;

import com.hse.finance.visitor.DataExportVisitor;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FinanceData {
    private List<BankAccount> accounts = new ArrayList<>();
    private List<Category> categories = new ArrayList<>();
    private List<Operation> operations = new ArrayList<>();

    public FinanceData() {
    }

    public FinanceData(List<BankAccount> accounts, List<Category> categories, List<Operation> operations) {
        this.accounts = accounts;
        this.categories = categories;
        this.operations = operations;
    }

    public List<BankAccount> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<BankAccount> accounts) {
        this.accounts = accounts;
    }

    public List<Category> getCategories() {
        return categories;
    }

    public void setCategories(List<Category> categories) {
        this.categories = categories;
    }

    public List<Operation> getOperations() {
        return operations;
    }

    public void setOperations(List<Operation> operations) {
        this.operations = operations;
    }

    public void accept(DataExportVisitor visitor, Path path) {
        visitor.start(path);
        accounts.forEach(visitor::visitBankAccount);
        categories.forEach(visitor::visitCategory);
        operations.forEach(visitor::visitOperation);
        visitor.finish();
    }
}
