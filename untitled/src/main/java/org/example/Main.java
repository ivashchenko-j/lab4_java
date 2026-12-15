package org.example;

import java.util.List;
import java.util.Scanner;

/**
 * Головний клас програми з консольним меню для роботи з магазином одягу.
 * Товари (Clothes, Pants, Shirts, Jeans, TShirt) зберігаються в об'єкті Store.
 * Під час запуску дані зчитуються з input.txt, під час завершення записуються назад.
 * Створені через меню товари додатково зберігаються в базі даних (JDBC).
 * Шлях до конфігураційного файлу БД передається першим аргументом командного рядка.
 */
public class Main {
    /** Ім'я файлу для зберігання даних. */
    private static final String FILE_NAME = "input.txt";

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка: args[0] - шлях до конфігурації БД
     */
    public static void main(String[] args) {
        System.out.println("=== Практична робота №12 ===");
        System.out.println("Збереження даних у базі даних (JDBC)");
        System.out.println("Предметна область: Одяг");

        Scanner scanner = new Scanner(System.in);
        Store store = new Store("Магазин одягу");
        FileManager.load(FILE_NAME, store);

        String configPath = null;
        if (args.length > 0) {
            configPath = args[0];
        }
        DatabaseManager db = new DatabaseManager(configPath);
        int choice = 0;

        do {
            System.out.println("\n--- CONSOLE MENU ---");
            System.out.println("1. Пошук об’єкта");
            System.out.println("2. Додати новий товар");
            System.out.println("3. Вивести інформацію про всі товари");
            System.out.println("4. Завершити роботу програми");
            System.out.print("Оберіть пункт меню (1-4): ");

            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число від 1 до 4.");
                scanner.next();
                continue;
            }

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    searchMenu(scanner, store);
                    break;
                case 2:
                    createItem(scanner, store, db);
                    break;
                case 3:
                    printAllItems(store);
                    break;
                case 4:
                    db.close();
                    FileManager.save(store, FILE_NAME);
                    System.out.println("Завершення роботи програми...");
                    break;
                default:
                    System.out.println("Помилка: такого пункту меню не існує. Спробуйте ще раз.");
            }
        } while (choice != 4);

        scanner.close();
    }

    // ===================== ПОШУК =====================

    /**
     * Підменю пошуку: дозволяє обрати критерій і виконати пошук
     * або повернутися до головного меню.
     *
     * @param scanner сканер для зчитування вводу
     * @param store   магазин, у якому виконується пошук (не змінюється)
     */
    private static void searchMenu(Scanner scanner, Store store) {
        int choice;
        do {
            System.out.println("\n--- ПОШУК ОБ'ЄКТА ---");
            System.out.println("1. За назвою");
            System.out.println("2. За кольором");
            System.out.println("3. За сезоном");
            System.out.println("4. За діапазоном ціни");
            System.out.println("0. Повернутися до головного меню");
            System.out.print("Оберіть критерій (0-4): ");

            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число від 0 до 4.");
                scanner.next();
                choice = -1;
                continue;
            }

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    runSearchByName(scanner, store);
                    break;
                case 2:
                    runSearchByColor(scanner, store);
                    break;
                case 3:
                    runSearchBySeason(scanner, store);
                    break;
                case 4:
                    runSearchByPrice(scanner, store);
                    break;
                case 0:
                    System.out.println("Повернення до головного меню.");
                    break;
                default:
                    System.out.println("Помилка: такого критерію не існує.");
            }
        } while (choice != 0);
    }

    /**
     * Зчитує запит, виконує пошук за назвою і виводить результат.
     *
     * @param scanner сканер для зчитування вводу
     * @param store   магазин
     */
    private static void runSearchByName(Scanner scanner, Store store) {
        String text = readNonEmptyString(scanner, "Введіть назву або її частину: ");
        printSearchResult(store, store.searchByName(text));
    }

    /**
     * Зчитує запит, виконує пошук за кольором і виводить результат.
     *
     * @param scanner сканер для зчитування вводу
     * @param store   магазин
     */
    private static void runSearchByColor(Scanner scanner, Store store) {
        String text = readNonEmptyString(scanner, "Введіть колір: ");
        printSearchResult(store, store.searchByColor(text));
    }

    /**
     * Зчитує сезон, виконує пошук за сезоном і виводить результат.
     *
     * @param scanner сканер для зчитування вводу
     * @param store   магазин
     */
    private static void runSearchBySeason(Scanner scanner, Store store) {
        Season season = readSeason(scanner);
        printSearchResult(store, store.searchBySeason(season));
    }

    /**
     * Зчитує діапазон ціни, виконує пошук за ціною і виводить результат.
     *
     * @param scanner сканер для зчитування вводу
     * @param store   магазин
     */
    private static void runSearchByPrice(Scanner scanner, Store store) {
        double min = readDouble(scanner, "Мінімальна ціна: ");
        double max = readDouble(scanner, "Максимальна ціна: ");
        if (min > max) {
            System.out.println("Помилка: мінімальна ціна більша за максимальну.");
            return;
        }
        printSearchResult(store, store.searchByPrice(min, max));
    }

    /**
     * Виводить результат пошуку: знайдені товари з кількістю
     * або повідомлення про їх відсутність.
     *
     * @param store  магазин (для отримання кількості)
     * @param result список знайдених товарів
     */
    private static void printSearchResult(Store store, List<Clothes> result) {
        System.out.println("\n--- Результат пошуку ---");
        if (result.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку.");
            return;
        }
        System.out.println("Знайдено об'єктів: " + result.size());
        for (int i = 0; i < result.size(); i++) {
            Clothes item = result.get(i);
            System.out.println((i + 1) + ". [" + item.getClass().getSimpleName() + "] "
                    + item.toString() + " | кількість: " + store.getQuantity(item));
        }
    }

    /**
     * Зчитує непорожній рядок з клавіатури, поки не буде введено коректне значення.
     *
     * @param scanner сканер для зчитування вводу
     * @param prompt  підказка для користувача
     * @return введений рядок
     */
    private static String readNonEmptyString(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String text = scanner.nextLine().trim();
            if (!text.isEmpty()) {
                return text;
            }
            System.out.println("Помилка: значення не може бути порожнім.");
        }
    }

    // ===================== СТВОРЕННЯ ОБ'ЄКТІВ =====================

    /**
     * Дозволяє обрати тип об'єкта, ввести дані та кількість, додати товар
     * у магазин методом addNewClothes і зберегти його в БД запитом INSERT.
     * Введення 0 на виборі типу повертає до головного меню без створення об'єкта.
     *
     * @param scanner сканер для зчитування вводу
     * @param store   магазин, до якого додається товар
     * @param db      менеджер бази даних
     */
    private static void createItem(Scanner scanner, Store store, DatabaseManager db) {
        int type = readType(scanner);
        if (type == 0) {
            System.out.println("Повернення до головного меню.");
            return;
        }

        try {
            System.out.print("Введіть назву (Name): ");
            String name = scanner.nextLine();

            System.out.print("Введіть розмір (Size): ");
            String size = scanner.nextLine();

            System.out.print("Введіть колір (Color): ");
            String color = scanner.nextLine();

            double price = readDouble(scanner, "Введіть ціну (Price): ");

            Season season = readSeason(scanner);

            Clothes item;
            switch (type) {
                case 1:
                    item = new Clothes(name, size, color, price, season);
                    break;
                case 2: {
                    double length = readDouble(scanner, "Введіть довжину в см (Length): ");
                    item = new Pants(name, size, color, price, season, length);
                    break;
                }
                case 3: {
                    System.out.print("Введіть тип коміра (Collar): ");
                    String collar = scanner.nextLine();
                    item = new Shirts(name, size, color, price, season, collar);
                    break;
                }
                case 4: {
                    double length = readDouble(scanner, "Введіть довжину в см (Length): ");
                    System.out.print("Введіть крій (Fit): ");
                    String fit = scanner.nextLine();
                    item = new Jeans(name, size, color, price, season, length, fit);
                    break;
                }
                default: {
                    System.out.print("Введіть тип коміра (Collar): ");
                    String collar = scanner.nextLine();
                    System.out.print("Введіть текст принта (Print): ");
                    String printText = scanner.nextLine();
                    item = new TShirt(name, size, color, price, season, collar, printText);
                }
            }

            int quantity = readPositiveInt(scanner, "Введіть кількість (Quantity): ");

            store.addNewClothes(item, quantity);
            System.out.println("Успішно додано: " + item);
            System.out.println("Кількість у магазині: " + store.getQuantity(item));

            db.insertClothes(item, quantity);

        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
        }
    }

    /**
     * Зчитує тип об'єкта за номером, поки не буде введено коректне значення.
     *
     * @param scanner сканер для зчитування вводу
     * @return номер типу (1-5) або 0 для повернення до меню
     */
    private static int readType(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Оберіть тип об'єкта ---");
            System.out.println("1 - Clothes (одяг)");
            System.out.println("2 - Pants (штани)");
            System.out.println("3 - Shirts (сорочка)");
            System.out.println("4 - Jeans (джинси)");
            System.out.println("5 - TShirt (футболка)");
            System.out.println("0 - Повернутися до головного меню");
            System.out.print("Ваш вибір: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число від 0 до 5.");
                scanner.next();
                continue;
            }
            int n = scanner.nextInt();
            scanner.nextLine();
            if (n >= 0 && n <= 5) {
                return n;
            }
            System.out.println("Помилка: такого типу не існує.");
        }
    }

    /**
     * Зчитує дійсне число з клавіатури, поки не буде введено коректне значення.
     *
     * @param scanner сканер для зчитування вводу
     * @param prompt  підказка для користувача
     * @return введене число
     */
    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (scanner.hasNextDouble()) {
                double value = scanner.nextDouble();
                scanner.nextLine();
                return value;
            }
            System.out.println("Помилка: введіть число.");
            scanner.next();
        }
    }

    /**
     * Зчитує додатне ціле число з клавіатури, поки не буде введено коректне значення.
     *
     * @param scanner сканер для зчитування вводу
     * @param prompt  підказка для користувача
     * @return введене число (більше за 0)
     */
    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число.");
                scanner.next();
                continue;
            }
            int value = scanner.nextInt();
            scanner.nextLine();
            if (value > 0) {
                return value;
            }
            System.out.println("Помилка: кількість має бути більшою за 0.");
        }
    }

    /**
     * Зчитує сезон з клавіатури за номером, поки не буде введено коректне значення.
     *
     * @param scanner сканер для зчитування вводу
     * @return обраний сезон
     */
    private static Season readSeason(Scanner scanner) {
        Season[] seasons = Season.values();
        while (true) {
            System.out.println("Оберіть сезон:");
            for (int i = 0; i < seasons.length; i++) {
                System.out.println("  " + (i + 1) + " - " + seasons[i].getDisplayName());
            }
            System.out.print("Ваш вибір: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число.");
                scanner.next();
                continue;
            }
            int n = scanner.nextInt();
            scanner.nextLine();
            if (n >= 1 && n <= seasons.length) {
                return seasons[n - 1];
            }
            System.out.println("Помилка: номер поза діапазоном.");
        }
    }

    // ===================== ВИВЕДЕННЯ =====================

    /**
     * Виводить усі товари магазину з кількістю. Елементи обробляються через
     * посилання базового типу Clothes, а виклик toString() визначається реальним
     * типом об'єкта (поліморфізм).
     *
     * @param store магазин
     */
    private static void printAllItems(Store store) {
        System.out.println("\n--- " + store.getName() + ": усі товари ---");
        if (store.getSize() == 0) {
            System.out.println("Магазин порожній.");
            return;
        }
        for (int i = 0; i < store.getSize(); i++) {
            Clothes item = store.getItem(i);
            System.out.println((i + 1) + ". [" + item.getClass().getSimpleName() + "] "
                    + item.toString() + " | кількість: " + store.getQuantityAt(i));
        }
    }
}