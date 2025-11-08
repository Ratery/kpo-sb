package com.hse.finance.command;

import com.hse.finance.facade.BankAccountFacade;
import com.hse.finance.facade.CategoryFacade;
import com.hse.finance.facade.OperationFacade;
import com.hse.finance.visitor.DataExportVisitor;
import com.hse.finance.storage.FinanceData;

import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

public class ExportDataCommand extends ConsoleCommand {
    private final BankAccountFacade accountFacade;
    private final CategoryFacade categoryFacade;
    private final OperationFacade operationFacade;
    private final Map<String, DataExportVisitor> exporters;

    public ExportDataCommand(Scanner scanner,
                             BankAccountFacade accountFacade,
                             CategoryFacade categoryFacade,
                             OperationFacade operationFacade,
                             Map<String, DataExportVisitor> exporters) {
        super(scanner);
        this.accountFacade = accountFacade;
        this.categoryFacade = categoryFacade;
        this.operationFacade = operationFacade;
        this.exporters = exporters;
    }

    @Override
    public String name() {
        return "Экспорт данных";
    }

    @Override
    public void execute() {
        System.out.print("Формат (json/csv/yaml): ");
        String format = scanner.nextLine().trim().toLowerCase();
        DataExportVisitor exporter = exporters.get(format);
        if (exporter == null) {
            System.out.println("Неизвестный формат.");
            return;
        }
        System.out.print("Путь для сохранения: ");
        Path path = Path.of(scanner.nextLine());
        FinanceData data = new FinanceData(
                accountFacade.listAccounts(),
                categoryFacade.listCategories(),
                operationFacade.listOperations()
        );
        data.accept(exporter, path);
        System.out.println("Экспорт завершён.");
    }
}
