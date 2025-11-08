package com.hse.finance.command;

import com.hse.finance.domain.Category;
import com.hse.finance.facade.CategoryFacade;

import java.util.Scanner;

public class ListCategoriesCommand extends ConsoleCommand {
    private final CategoryFacade facade;

    public ListCategoriesCommand(Scanner scanner, CategoryFacade facade) {
        super(scanner);
        this.facade = facade;
    }

    @Override
    public String name() {
        return "Категории";
    }

    @Override
    public void execute() {
        System.out.println("Список категорий:");
        for (Category category : facade.listCategories()) {
            System.out.printf("%s | %s | %s%n", category.getId(), category.getType(), category.getName());
        }
    }
}
