package com.hse.finance.command;

import com.hse.finance.facade.PersistenceFacade;
import com.hse.finance.repository.BankAccountRepository;
import com.hse.finance.repository.CategoryRepository;
import com.hse.finance.repository.OperationRepository;
import com.hse.finance.storage.FinanceData;
import com.hse.finance.template.DataImporter;

import java.nio.file.Path;
import java.util.Map;
import java.util.Scanner;

public class ImportDataCommand extends ConsoleCommand {
    private final PersistenceFacade persistenceFacade;
    private final BankAccountRepository bankAccountRepository;
    private final CategoryRepository categoryRepository;
    private final OperationRepository operationRepository;
    private final Map<String, DataImporter> importers;

    public ImportDataCommand(Scanner scanner,
                             PersistenceFacade persistenceFacade,
                             BankAccountRepository bankAccountRepository,
                             CategoryRepository categoryRepository,
                             OperationRepository operationRepository,
                             Map<String, DataImporter> importers) {
        super(scanner);
        this.persistenceFacade = persistenceFacade;
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
        this.importers = importers;
    }

    @Override
    public String name() {
        return "Импорт данных";
    }

    @Override
    public void execute() {
        System.out.print("Формат (json/csv/yaml): ");
        String format = scanner.nextLine().trim().toLowerCase();
        DataImporter importer = importers.get(format);
        if (importer == null) {
            System.out.println("Неизвестный формат.");
            return;
        }
        System.out.print("Путь к файлу: ");
        Path path = Path.of(scanner.nextLine());
        FinanceData data = importer.importFile(path);
        persistenceFacade.replaceData(data, bankAccountRepository, categoryRepository, operationRepository);
        System.out.println("Импорт завершён.");
    }
}
