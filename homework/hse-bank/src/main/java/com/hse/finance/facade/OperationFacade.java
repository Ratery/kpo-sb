package com.hse.finance.facade;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.domain.Category;
import com.hse.finance.domain.Operation;
import com.hse.finance.domain.OperationType;
import com.hse.finance.domain.exception.EntityNotFoundException;
import com.hse.finance.factory.FinanceEntityFactory;
import com.hse.finance.repository.OperationRepository;
import org.springframework.context.annotation.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class OperationFacade {
    private final OperationRepository repository;
    private final BankAccountFacade bankAccountFacade;
    private final CategoryFacade categoryFacade;
    private final FinanceEntityFactory factory;

    public OperationFacade(OperationRepository repository,
                           BankAccountFacade bankAccountFacade,
                           CategoryFacade categoryFacade,
                           FinanceEntityFactory factory) {
        this.repository = repository;
        this.bankAccountFacade = bankAccountFacade;
        this.categoryFacade = categoryFacade;
        this.factory = factory;
    }

    public Operation createOperation(String accountId,
                                      String categoryId,
                                      OperationType type,
                                      BigDecimal amount,
                                      LocalDate date,
                                      String description) {
        BankAccount account = bankAccountFacade.getAccount(accountId);
        Category category = categoryFacade.getCategory(categoryId);
        Operation operation = factory.createOperation(type, account, category, amount, date, description);
        account.applyOperation(operation);
        repository.save(operation);
        bankAccountFacade.updateBalance(account);
        return operation;
    }

    public void deleteOperation(String operationId) {
        Operation operation = repository.findById(operationId)
                .orElseThrow(() -> new EntityNotFoundException("Operation not found"));
        BankAccount account = bankAccountFacade.getAccount(operation.getBankAccountId());
        account.reverseOperation(operation);
        repository.delete(operationId);
        bankAccountFacade.updateBalance(account);
    }

    public List<Operation> listOperations() {
        return repository.findAll();
    }

    public List<Operation> listOperationsForAccount(String accountId) {
        return repository.findByAccount(accountId);
    }
}
