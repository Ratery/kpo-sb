package com.hse.finance.command;

import com.hse.finance.domain.Operation;
import com.hse.finance.facade.OperationFacade;

import java.util.Scanner;

public class ListOperationsCommand extends ConsoleCommand {
    private final OperationFacade facade;

    public ListOperationsCommand(Scanner scanner, OperationFacade facade) {
        super(scanner);
        this.facade = facade;
    }

    @Override
    public String name() {
        return "Операции";
    }

    @Override
    public void execute() {
        System.out.println("Список операций:");
        for (Operation operation : facade.listOperations()) {
            System.out.printf("%s | %s | %s | %s | %s | %s%n",
                    operation.getId(),
                    operation.getType(),
                    operation.getBankAccountId(),
                    operation.getCategoryId(),
                    operation.getAmount(),
                    operation.getDate());
        }
    }
}
