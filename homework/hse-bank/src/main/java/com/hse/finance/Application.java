package com.hse.finance;

import com.hse.finance.command.Command;
import com.hse.finance.command.ExitCommand.ExitSignal;
import com.hse.finance.facade.PersistenceFacade;
import com.hse.finance.repository.BankAccountRepository;
import com.hse.finance.repository.CategoryRepository;
import com.hse.finance.repository.OperationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import com.hse.finance.config.FinanceConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

@SpringBootApplication(classes = {FinanceConfiguration.class})
public class Application implements CommandLineRunner {

    private final List<Command> commands;
    private final PersistenceFacade persistenceFacade;
    private final BankAccountRepository bankAccountRepository;
    private final CategoryRepository categoryRepository;
    private final OperationRepository operationRepository;
    private final Scanner scanner;

    public Application(List<Command> commands,
                       PersistenceFacade persistenceFacade,
                       BankAccountRepository bankAccountRepository,
                       CategoryRepository categoryRepository,
                       OperationRepository operationRepository,
                       Scanner scanner) {
        this.commands = commands;
        this.persistenceFacade = persistenceFacade;
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.operationRepository = operationRepository;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) {
        persistenceFacade.load(bankAccountRepository, categoryRepository, operationRepository);
        System.out.println("Добро пожаловать в модуль учета финансов!");
        mainLoop();
    }

    private void mainLoop() {
        while (true) {
            try {
                printMenu();
                System.out.print("Выберите команду: ");
                String input = scanner.nextLine();
                int index = Integer.parseInt(input);
                if (index < 1 || index > commands.size()) {
                    System.out.println("Неверный номер команды.");
                    continue;
                }
                Command command = commands.get(index - 1);
                command.execute();
            } catch (ExitSignal signal) {
                persistenceFacade.save(bankAccountRepository, categoryRepository, operationRepository);
                System.out.println("Данные сохранены. До свидания!");
                return;
            } catch (NoSuchElementException e) {
                persistenceFacade.save(bankAccountRepository, categoryRepository, operationRepository);
                System.out.println("Ввод завершён. Данные сохранены.");
                return;
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        for (int i = 0; i < commands.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, commands.get(i).name());
        }
    }
}
