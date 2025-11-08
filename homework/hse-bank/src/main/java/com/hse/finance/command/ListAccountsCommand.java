package com.hse.finance.command;

import com.hse.finance.domain.BankAccount;
import com.hse.finance.facade.BankAccountFacade;

import java.util.Scanner;

public class ListAccountsCommand extends ConsoleCommand {
    private final BankAccountFacade facade;

    public ListAccountsCommand(Scanner scanner, BankAccountFacade facade) {
        super(scanner);
        this.facade = facade;
    }

    @Override
    public String name() {
        return "Счета";
    }

    @Override
    public void execute() {
        System.out.println("Список счетов:");
        for (BankAccount account : facade.listAccounts()) {
            System.out.printf("%s | %s | Баланс: %s%n", account.getId(), account.getName(), account.getBalance());
        }
    }
}
