package com.hse.finance.command;

import com.hse.finance.domain.Ids;

import java.util.Scanner;

public abstract class ConsoleCommand implements Command {
    protected final Scanner scanner;

    protected ConsoleCommand(Scanner scanner) {
        this.scanner = scanner;
    }

    protected String readId(String prompt) {
        System.out.print(prompt);
        return Ids.requireId(scanner.nextLine());
    }
}
