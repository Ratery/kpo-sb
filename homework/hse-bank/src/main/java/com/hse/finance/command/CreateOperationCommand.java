package com.hse.finance.command;

import com.hse.finance.domain.OperationType;
import com.hse.finance.facade.OperationFacade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Scanner;

public class CreateOperationCommand extends ConsoleCommand {
    private final OperationFacade facade;

    public CreateOperationCommand(Scanner scanner, OperationFacade facade) {
        super(scanner);
        this.facade = facade;
    }

    @Override
    public String name() {
        return "Добавить операцию";
    }

    @Override
    public void execute() {
        String accountId = readId("ID счёта: ");
        String categoryId = readId("ID категории: ");
        System.out.print("Тип (INCOME/EXPENSE): ");
        OperationType type = OperationType.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.print("Сумма: ");
        BigDecimal amount = new BigDecimal(scanner.nextLine());
        System.out.print("Дата (YYYY-MM-DD): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());
        System.out.print("Описание: ");
        String description = scanner.nextLine();
        facade.createOperation(accountId, categoryId, type, amount, date, description);
        System.out.println("Операция добавлена.");
    }
}
