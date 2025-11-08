package com.hse.finance.command;

import com.hse.finance.domain.CategoryType;
import com.hse.finance.facade.CategoryFacade;

import java.util.Scanner;

public class CreateCategoryCommand extends ConsoleCommand {
    private final CategoryFacade facade;

    public CreateCategoryCommand(Scanner scanner, CategoryFacade facade) {
        super(scanner);
        this.facade = facade;
    }

    @Override
    public String name() {
        return "Создать категорию";
    }

    @Override
    public void execute() {
        System.out.print("Название категории: ");
        String name = scanner.nextLine();
        System.out.print("Тип (INCOME/EXPENSE): ");
        CategoryType type = CategoryType.valueOf(scanner.nextLine().trim().toUpperCase());
        facade.createCategory(name, type);
        System.out.println("Категория создана.");
    }
}
