package com.hse.finance.command;

import com.hse.finance.facade.BankAccountFacade;

import java.math.BigDecimal;
import java.util.Scanner;

public class CreateAccountCommand extends ConsoleCommand {
    private final BankAccountFacade facade;

    public CreateAccountCommand(Scanner scanner, BankAccountFacade facade) {
        super(scanner);
        this.facade = facade;
    }

    @Override
    public String name() {
        return "Создать счёт";
    }

    @Override
    public void execute() {
        System.out.print("Название счёта: ");
        String name = scanner.nextLine();
        System.out.print("Начальный баланс: ");
        BigDecimal balance = new BigDecimal(scanner.nextLine());
        facade.createAccount(name, balance);
        System.out.println("Счёт создан.");
    }
}
