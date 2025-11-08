package com.hse.finance.repository;

import com.hse.finance.domain.BankAccount;

public class InMemoryBankAccountRepository extends InMemoryRepository<BankAccount> implements BankAccountRepository {
    public InMemoryBankAccountRepository() {
        super(BankAccount::getId);
    }
}
