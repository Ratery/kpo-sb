package com.hse.finance.command;

import com.hse.finance.domain.OperationType;
import com.hse.finance.facade.AnalyticsFacade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Scanner;

public class AnalyticsReportCommand extends ConsoleCommand {
    private final AnalyticsFacade analyticsFacade;

    public AnalyticsReportCommand(Scanner scanner, AnalyticsFacade analyticsFacade) {
        super(scanner);
        this.analyticsFacade = analyticsFacade;
    }

    @Override
    public String name() {
        return "Аналитика";
    }

    @Override
    public void execute() {
        System.out.print("Дата начала (YYYY-MM-DD): ");
        LocalDate from = LocalDate.parse(scanner.nextLine());
        System.out.print("Дата конца (YYYY-MM-DD): ");
        LocalDate to = LocalDate.parse(scanner.nextLine());
        BigDecimal net = analyticsFacade.netIncome(from, to);
        System.out.printf("Чистый результат: %s%n", net);
        Map<String, BigDecimal> expenses = analyticsFacade.groupByCategory(from, to, OperationType.EXPENSE);
        System.out.println("Расходы по категориям:");
        expenses.forEach((category, amount) -> System.out.printf("%s: %s%n", category, amount));
    }
}
