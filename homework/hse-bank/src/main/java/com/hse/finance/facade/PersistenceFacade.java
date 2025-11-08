package com.hse.finance.facade;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.Operation;
import com.hse.finance.repository.BankAccountRepository;
import com.hse.finance.repository.CategoryRepository;
import com.hse.finance.repository.OperationRepository;
import com.hse.finance.storage.FinanceData;
import com.hse.finance.storage.Storage;
import org.springframework.context.annotation.Component;

import java.util.List;

@Component
public class PersistenceFacade {
    private final Storage storage;

    public PersistenceFacade(Storage storage) {
        this.storage = storage;
    }

    public void load(BankAccountRepository accountRepository,
                     CategoryRepository categoryRepository,
                     OperationRepository operationRepository) {
        replaceData(storage.load(), accountRepository, categoryRepository, operationRepository);
    }

    public void save(BankAccountRepository accountRepository,
                     CategoryRepository categoryRepository,
                     OperationRepository operationRepository) {
        List<BankAccount> accounts = accountRepository.findAll();
        List<Category> categories = categoryRepository.findAll();
        List<Operation> operations = operationRepository.findAll();
        storage.save(new FinanceData(accounts, categories, operations));
    }

    public void replaceData(FinanceData data,
                            BankAccountRepository accountRepository,
                            CategoryRepository categoryRepository,
                            OperationRepository operationRepository) {
        accountRepository.replaceAll(data.getAccounts());
        categoryRepository.replaceAll(data.getCategories());
        operationRepository.replaceAll(data.getOperations());
    }
}
