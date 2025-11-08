package com.hse.finance.facade;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.exception.EntityNotFoundException;
import com.hse.finance.factory.FinanceEntityFactory;
import com.hse.finance.repository.BankAccountRepository;
import org.springframework.context.annotation.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BankAccountFacade {
    private final BankAccountRepository repository;
    private final FinanceEntityFactory factory;

    public BankAccountFacade(BankAccountRepository repository, FinanceEntityFactory factory) {
        this.repository = repository;
        this.factory = factory;
    }

    public BankAccount createAccount(String name, BigDecimal initialBalance) {
        BankAccount account = factory.createBankAccount(name, initialBalance);
        repository.save(account);
        return account;
    }

    public List<BankAccount> listAccounts() {
        return repository.findAll();
    }

    public BankAccount renameAccount(String id, String name) {
        BankAccount account = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
        account.setName(name);
        repository.save(account);
        return account;
    }

    public void updateBalance(BankAccount account) {
        repository.save(account);
    }

    public void deleteAccount(String id) {
        repository.delete(id);
    }

    public BankAccount getAccount(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Account not found"));
    }
}
