package com.hse.finance.command;

public class ExitCommand implements Command {
    @Override
    public String name() {
        return "Выход";
    }

    @Override
    public void execute() {
        System.out.println("Завершение работы...");
        throw new ExitSignal();
    }

    public static class ExitSignal extends RuntimeException {
    }
}
