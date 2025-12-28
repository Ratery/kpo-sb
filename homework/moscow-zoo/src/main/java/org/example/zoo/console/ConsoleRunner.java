package org.example.zoo.console;

import org.example.zoo.domain.*;
import org.example.zoo.service.ZooService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

@Component
public class ConsoleRunner implements CommandLineRunner {
    private final ZooService zooService;

    public ConsoleRunner(ZooService zooService) {
        this.zooService = zooService;
    }

    @Override
    public void run(String... args) {
        System.out.println("Добро пожаловать в ERP Московского зоопарка!");
        seedDemoThings();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean exit = false;
            while (!exit) {
                printMenu();
                String choice = readLine(scanner, "> ");
                switch (choice) {
                    case "1" -> addAnimalFlow(scanner);
                    case "2" -> printAnimalCount();
                    case "3" -> printTotalFood();
                    case "4" -> printContactZooList();
                    case "5" -> printInventory();
                    case "0" -> exit = true;
                    default -> System.out.println("Неизвестная команда. Пожалуйста, повторите ввод.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Ввода нет, завершение программы.");
        }
        System.out.println("Программа завершена.");
    }

    private void seedDemoThings() {
        zooService.addThing(new Table("Стол для ветеринаров"));
        zooService.addThing(new Computer("Кассовый компьютер"));
    }

    private void printMenu() {
        System.out.println();
        System.out.println("Выберите действие:");
        System.out.println("1 - Принять новое животное");
        System.out.println("2 - Количество животных в зоопарке");
        System.out.println("3 - Сколько корма нужно в сутки");
        System.out.println("4 - Список животных для контактного зоопарка");
        System.out.println("5 - Инвентаризационный отчет");
        System.out.println("0 - Выход");
    }

    private void addAnimalFlow(Scanner scanner) {
        System.out.println("Выберите тип животного: 1-Кролик, 2-Обезьяна, 3-Тигр, 4-Волк");
        String type = readLine(scanner, "> ");
        String name = readLine(scanner, "Имя: ");
        int food = readInt(scanner, "Сколько кг еды в сутки требуется: ");
        boolean healthy = readBoolean(scanner, "Животное здорово? (y/n): ");

        int kindness = 0;
        if ("1".equals(type) || "2".equals(type)) {
            kindness = readInt(scanner, "Уровень доброты (0-10): ");
        }

        Animal animal = switch (type) {
            case "1" -> new Rabbit(name, food, healthy, kindness);
            case "2" -> new Monkey(name, food, healthy, kindness);
            case "3" -> new Tiger(name, food, healthy);
            case "4" -> new Wolf(name, food, healthy);
            default -> null;
        };

        if (animal == null) {
            System.out.println("Неверный тип животного.");
            return;
        }

        boolean accepted = zooService.admitAnimal(animal);
        if (accepted) {
            System.out.printf("Животное %s принято в зоопарк с номером %d.%n", animal.getName(), animal.getInventoryNumber());
        } else {
            System.out.printf("Животное %s не прошло проверку ветеринара.%n", animal.getName());
        }
    }

    private void printAnimalCount() {
        System.out.printf("В зоопарке %d животных.%n", zooService.countAnimals());
    }

    private void printTotalFood() {
        System.out.printf("Всего требуется %d кг корма в сутки.%n", zooService.totalFoodRequirement());
    }

    private void printContactZooList() {
        List<Herbo> candidates = zooService.contactZooCandidates();
        if (candidates.isEmpty()) {
            System.out.println("Нет животных, доступных для контактного зоопарка.");
            return;
        }
        System.out.println("Животные для контактного зоопарка:");
        candidates.forEach(a -> System.out.printf("- %s (доброта %d)%n", a.getName(), a.getKindnessLevel()));
    }

    private void printInventory() {
        System.out.println("Инвентаризация зоопарка:");
        zooService.inventoryReport().forEach(item -> {
            if (item instanceof Animal animal) {
                System.out.printf("- Животное: %s%n", animal);
            } else if (item instanceof Thing thing) {
                System.out.printf("- Вещь: %s%n", thing);
            }
        });
    }

    private int readInt(Scanner scanner, String prompt) {
        while (true) {
            String line = readLine(scanner, prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Пожалуйста, введите число.");
            }
        }
    }

    private boolean readBoolean(Scanner scanner, String prompt) {
        while (true) {
            String line = readLine(scanner, prompt);
            String input = line.trim().toLowerCase();
            if (input.startsWith("y") || input.equals("да")) {
                return true;
            }
            if (input.startsWith("n") || input.equals("нет")) {
                return false;
            }
            System.out.println("Ответьте y/n или да/нет.");
        }
    }

    private String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
