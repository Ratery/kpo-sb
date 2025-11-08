package com.hse.finance.config;

import com.hse.finance.analytics.AnalyticsService;
import com.hse.finance.command.*;
import com.hse.finance.command.decorators.TimedCommand;
import com.hse.finance.facade.AnalyticsFacade;
import com.hse.finance.facade.BankAccountFacade;
import com.hse.finance.facade.CategoryFacade;
import com.hse.finance.facade.OperationFacade;
import com.hse.finance.facade.PersistenceFacade;
import com.hse.finance.factory.FinanceEntityFactory;
import com.hse.finance.visitor.CsvExportVisitor;
import com.hse.finance.visitor.DataExportVisitor;
import com.hse.finance.visitor.JsonExportVisitor;
import com.hse.finance.visitor.YamlExportVisitor;
import com.hse.finance.template.CsvDataImporter;
import com.hse.finance.template.DataImporter;
import com.hse.finance.template.JsonDataImporter;
import com.hse.finance.template.YamlDataImporter;
import com.hse.finance.repository.BankAccountRepository;
import com.hse.finance.repository.CategoryRepository;
import com.hse.finance.repository.InMemoryBankAccountRepository;
import com.hse.finance.repository.InMemoryCategoryRepository;
import com.hse.finance.repository.InMemoryOperationRepository;
import com.hse.finance.repository.OperationRepository;
import com.hse.finance.proxy.CachedStorageProxy;
import com.hse.finance.storage.FileStorage;
import com.hse.finance.storage.Storage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

@SpringBootApplication
@Configuration
public class FinanceConfiguration {

    @Bean
    public Storage storage() {
        return new CachedStorageProxy(new FileStorage(Path.of("data", "finance-data.json")));
    }

    @Bean
    public BankAccountRepository bankAccountRepository() {
        return new InMemoryBankAccountRepository();
    }

    @Bean
    public CategoryRepository categoryRepository() {
        return new InMemoryCategoryRepository();
    }

    @Bean
    public OperationRepository operationRepository() {
        return new InMemoryOperationRepository();
    }

    @Bean
    public FinanceEntityFactory financeEntityFactory() {
        return new FinanceEntityFactory();
    }

    @Bean
    public BankAccountFacade bankAccountFacade(BankAccountRepository repository,
                                               FinanceEntityFactory factory) {
        return new BankAccountFacade(repository, factory);
    }

    @Bean
    public CategoryFacade categoryFacade(CategoryRepository repository,
                                         FinanceEntityFactory factory) {
        return new CategoryFacade(repository, factory);
    }

    @Bean
    public OperationFacade operationFacade(OperationRepository repository,
                                           BankAccountFacade bankAccountFacade,
                                           CategoryFacade categoryFacade,
                                           FinanceEntityFactory factory) {
        return new OperationFacade(repository, bankAccountFacade, categoryFacade, factory);
    }

    @Bean
    public AnalyticsService analyticsService(OperationRepository repository) {
        return new AnalyticsService(repository);
    }

    @Bean
    public AnalyticsFacade analyticsFacade(AnalyticsService service,
                                           CategoryFacade categoryFacade) {
        return new AnalyticsFacade(service, categoryFacade);
    }

    @Bean
    public PersistenceFacade persistenceFacade(Storage storage) {
        return new PersistenceFacade(storage);
    }

    @Bean(destroyMethod = "")
    public Scanner scanner() {
        return new Scanner(System.in);
    }

    @Bean
    public JsonDataImporter jsonDataImporter() {
        return new JsonDataImporter();
    }

    @Bean
    public CsvDataImporter csvDataImporter() {
        return new CsvDataImporter();
    }

    @Bean
    public YamlDataImporter yamlDataImporter() {
        return new YamlDataImporter();
    }

    @Bean
    public JsonExportVisitor jsonExportVisitor() {
        return new JsonExportVisitor();
    }

    @Bean
    public CsvExportVisitor csvExportVisitor() {
        return new CsvExportVisitor();
    }

    @Bean
    public YamlExportVisitor yamlExportVisitor() {
        return new YamlExportVisitor();
    }

    @Bean
    public Map<String, DataImporter> dataImporters(JsonDataImporter jsonImporter,
                                                   CsvDataImporter csvImporter,
                                                   YamlDataImporter yamlImporter) {
        Map<String, DataImporter> importers = new HashMap<>();
        importers.put("json", jsonImporter);
        importers.put("csv", csvImporter);
        importers.put("yaml", yamlImporter);
        return importers;
    }

    @Bean
    public Map<String, DataExportVisitor> financeExporters(JsonExportVisitor jsonExporter,
                                                           CsvExportVisitor csvExporter,
                                                           YamlExportVisitor yamlExporter) {
        Map<String, DataExportVisitor> exporters = new HashMap<>();
        exporters.put("json", jsonExporter);
        exporters.put("csv", csvExporter);
        exporters.put("yaml", yamlExporter);
        return exporters;
    }

    @Bean
    public List<Command> commands(Scanner scanner,
                                  BankAccountFacade bankAccountFacade,
                                  CategoryFacade categoryFacade,
                                  OperationFacade operationFacade,
                                  AnalyticsFacade analyticsFacade,
                                  PersistenceFacade persistenceFacade,
                                  BankAccountRepository bankAccountRepository,
                                  CategoryRepository categoryRepository,
                                  OperationRepository operationRepository,
                                  Map<String, DataImporter> dataImporters,
                                  Map<String, DataExportVisitor> financeExporters) {
        List<Command> commands = new ArrayList<>();
        commands.add(new TimedCommand(new ListAccountsCommand(scanner, bankAccountFacade)));
        commands.add(new TimedCommand(new CreateAccountCommand(scanner, bankAccountFacade)));
        commands.add(new TimedCommand(new ListCategoriesCommand(scanner, categoryFacade)));
        commands.add(new TimedCommand(new CreateCategoryCommand(scanner, categoryFacade)));
        commands.add(new TimedCommand(new ListOperationsCommand(scanner, operationFacade)));
        commands.add(new TimedCommand(new CreateOperationCommand(scanner, operationFacade)));
        commands.add(new TimedCommand(new ImportDataCommand(scanner,
                persistenceFacade,
                bankAccountRepository,
                categoryRepository,
                operationRepository,
                dataImporters)));
        commands.add(new TimedCommand(new ExportDataCommand(scanner, bankAccountFacade, categoryFacade, operationFacade, financeExporters)));
        commands.add(new TimedCommand(new AnalyticsReportCommand(scanner, analyticsFacade)));
        commands.add(new ExitCommand());
        return commands;
    }
}
