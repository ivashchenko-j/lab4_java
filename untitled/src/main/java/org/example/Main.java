package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Головний клас програми з консольним меню для управління колекцією об'єктів
 * ієрархії Clothes (Clothes, Pants, Shirts, Jeans, TShirt).
 * Усі об'єкти зберігаються в одному списку з базовим типом Clothes.
 * Під час запуску користувач обирає джерело даних (TXT або JSON),
 * під час завершення дані записуються в обидва файли.
 * Підтримує пошук об'єктів за різними критеріями без зміни колекції.
 */
public class Main {
    /** Ім'я текстового файлу. */
    private static final String TXT_FILE = "input.txt";
    /** Ім'я JSON-файлу. */
    private static final String JSON_FILE = "input.json";

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        System.out.println("=== Практична робота №10 ===");
        System.out.println("Пошук у колекціях");
        System.out.println("Предметна область: Одяг");

        Scanner scanner = new Scanner(System.in);
        List<Clothes> clothesList = loadData(scanner);
        int choice = 0;

        do {
            System.out.println("\n--- CONSOLE MENU ---");
            System.out.println("1. Пошук об’єкта");
            System.out.println("2. Створити новий об’єкт");
            System.out.println("3. Вивести інформацію про всі об’єкти");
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
                    searchMenu(scanner, clothesList);
                    break;
                case 2:
                    createItem(scanner, clothesList);
                    break;
                case 3:
                    printAllClothes(clothesList);
                    break;
                case 4:
                    FileManager.save(clothesList, TXT_FILE);
                    JsonManager.save(clothesList, JSON_FILE);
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
     * @param scanner     сканер для зчитування вводу
     * @param clothesList колекція, у якій виконується пошук (не змінюється)
     */
    private static void searchMenu(Scanner scanner, List<Clothes> clothesList) {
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
                    runSearchByName(scanner, clothesList);
                    break;
                case 2:
                    runSearchByColor(scanner, clothesList);
                    break;
                case 3:
                    runSearchBySeason(scanner, clothesList);
                    break;
                case 4:
                    runSearchByPrice(scanner, clothesList);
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
     * Зчитує запит від користувача, виконує пошук за назвою і виводить результат.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList колекція для пошуку
     */
    private static void runSearchByName(Scanner scanner, List<Clothes> clothesList) {
        String text = readNonEmptyString(scanner, "Введіть назву або її частину: ");
        printSearchResult(searchByName(clothesList, text));
    }

    /**
     * Зчитує запит від користувача, виконує пошук за кольором і виводить результат.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList колекція для пошуку
     */
    private static void runSearchByColor(Scanner scanner, List<Clothes> clothesList) {
        String text = readNonEmptyString(scanner, "Введіть колір: ");
        printSearchResult(searchByColor(clothesList, text));
    }

    /**
     * Зчитує сезон, виконує пошук за сезоном і виводить результат.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList колекція для пошуку
     */
    private static void runSearchBySeason(Scanner scanner, List<Clothes> clothesList) {
        Season season = readSeason(scanner);
        printSearchResult(searchBySeason(clothesList, season));
    }

    /**
     * Зчитує діапазон ціни, виконує пошук за ціною і виводить результат.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList колекція для пошуку
     */
    private static void runSearchByPrice(Scanner scanner, List<Clothes> clothesList) {
        double min = readDouble(scanner, "Мінімальна ціна: ");
        double max = readDouble(scanner, "Максимальна ціна: ");
        if (min > max) {
            System.out.println("Помилка: мінімальна ціна більша за максимальну.");
            return;
        }
        printSearchResult(searchByPrice(clothesList, min, max));
    }

    /**
     * Шукає об'єкти, назва яких містить заданий текст (без урахування регістру).
     * Колекція не змінюється, результат повертається в новому списку.
     *
     * @param clothesList колекція для пошуку
     * @param text        шуканий текст
     * @return список знайдених об'єктів (порожній, якщо збігів немає)
     */
    private static List<Clothes> searchByName(List<Clothes> clothesList, String text) {
        List<Clothes> result = new ArrayList<>();
        String query = text.trim().toLowerCase();
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getName().toLowerCase().contains(query)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти за кольором (без урахування регістру).
     * Колекція не змінюється, результат повертається в новому списку.
     *
     * @param clothesList колекція для пошуку
     * @param color       шуканий колір
     * @return список знайдених об'єктів (порожній, якщо збігів немає)
     */
    private static List<Clothes> searchByColor(List<Clothes> clothesList, String color) {
        List<Clothes> result = new ArrayList<>();
        String query = color.trim();
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getColor().equalsIgnoreCase(query)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти за сезоном.
     * Колекція не змінюється, результат повертається в новому списку.
     *
     * @param clothesList колекція для пошуку
     * @param season      шуканий сезон
     * @return список знайдених об'єктів (порожній, якщо збігів немає)
     */
    private static List<Clothes> searchBySeason(List<Clothes> clothesList, Season season) {
        List<Clothes> result = new ArrayList<>();
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getSeason() == season) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає об'єкти, ціна яких лежить у заданому діапазоні (включно з межами).
     * Колекція не змінюється, результат повертається в новому списку.
     *
     * @param clothesList колекція для пошуку
     * @param min         мінімальна ціна
     * @param max         максимальна ціна
     * @return список знайдених об'єктів (порожній, якщо збігів немає)
     */
    private static List<Clothes> searchByPrice(List<Clothes> clothesList, double min, double max) {
        List<Clothes> result = new ArrayList<>();
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            if (item.getPrice() >= min && item.getPrice() <= max) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Виводить результат пошуку: знайдені об'єкти або повідомлення про їх відсутність.
     *
     * @param result список знайдених об'єктів
     */
    private static void printSearchResult(List<Clothes> result) {
        System.out.println("\n--- Результат пошуку ---");
        if (result.isEmpty()) {
            System.out.println("Жоден об'єкт не відповідає умовам пошуку.");
            return;
        }
        System.out.println("Знайдено об'єктів: " + result.size());
        for (int i = 0; i < result.size(); i++) {
            Clothes item = result.get(i);
            System.out.println((i + 1) + ". [" + item.getClass().getSimpleName() + "] " + item.toString());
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

    // ===================== ЗАВАНТАЖЕННЯ ДАНИХ =====================

    /**
     * Дозволяє обрати джерело даних і зчитує список об'єктів з нього.
     *
     * @param scanner сканер для зчитування вводу
     * @return список об'єктів (порожній, якщо обрано старт без даних або файл недоступний)
     */
    private static List<Clothes> loadData(Scanner scanner) {
        int source = readSource(scanner);
        switch (source) {
            case 1:
                return FileManager.load(TXT_FILE);
            case 2:
                return JsonManager.load(JSON_FILE);
            default:
                System.out.println("Старт з порожнім списком.");
                return new ArrayList<>();
        }
    }

    /**
     * Зчитує вибір джерела даних, поки не буде введено коректне значення.
     *
     * @param scanner сканер для зчитування вводу
     * @return 1 - TXT, 2 - JSON, 0 - порожній список
     */
    private static int readSource(Scanner scanner) {
        while (true) {
            System.out.println("\n--- Звідки зчитати дані? ---");
            System.out.println("1 - Текстовий файл (" + TXT_FILE + ")");
            System.out.println("2 - JSON-файл (" + JSON_FILE + ")");
            System.out.println("0 - Почати з порожнього списку");
            System.out.print("Ваш вибір: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число від 0 до 2.");
                scanner.next();
                continue;
            }
            int n = scanner.nextInt();
            scanner.nextLine();
            if (n >= 0 && n <= 2) {
                return n;
            }
            System.out.println("Помилка: такого пункту не існує.");
        }
    }

    // ===================== СТВОРЕННЯ ОБ'ЄКТІВ =====================

    /**
     * Дозволяє обрати тип об'єкта, ввести дані, створити об'єкт і додати його до списку.
     * Введення 0 на виборі типу повертає до головного меню без створення об'єкта.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList список, до якого додається новий об'єкт
     */
    private static void createItem(Scanner scanner, List<Clothes> clothesList) {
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

            clothesList.add(item);
            System.out.println("Успішно створено та додано: " + item);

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
     * Виводить список усіх створених об'єктів. Елементи обробляються через
     * посилання базового типу Clothes, а виклик toString() визначається реальним
     * типом об'єкта (поліморфізм).
     *
     * @param clothesList список об'єктів
     */
    private static void printAllClothes(List<Clothes> clothesList) {
        System.out.println("\n--- Список всього одягу ---");
        if (clothesList.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }
        for (int i = 0; i < clothesList.size(); i++) {
            Clothes item = clothesList.get(i);
            System.out.println((i + 1) + ". [" + item.getClass().getSimpleName() + "] " + item.toString());
        }
    }
}