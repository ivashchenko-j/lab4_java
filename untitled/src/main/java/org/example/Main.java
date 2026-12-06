package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Головний клас програми з консольним меню для управління колекцією об'єктів Clothes,
 * Pants та Shirts. Усі об'єкти зберігаються в одному списку з базовим типом Clothes.
 */
public class Main {

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        System.out.println("=== Практична робота №7 ===");
        System.out.println("Наслідування, поліморфізм, ArrayList");
        System.out.println("Предметна область: Одяг");

        Scanner scanner = new Scanner(System.in);
        List<Clothes> clothesList = new ArrayList<>();
        int choice = 0;

        do {
            System.out.println("\n--- CONSOLE MENU ---");
            System.out.println("1. Створити одяг (Clothes)");
            System.out.println("2. Створити штани (Pants)");
            System.out.println("3. Створити сорочку (Shirts)");
            System.out.println("4. Вивести інформацію про всі об’єкти");
            System.out.println("5. Завершити роботу");
            System.out.print("Оберіть пункт меню (1-5): ");

            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число від 1 до 5.");
                scanner.next();
                continue;
            }

            choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    createClothesItem(scanner, clothesList);
                    break;
                case 2:
                    createPantsItem(scanner, clothesList);
                    break;
                case 3:
                    createShirtsItem(scanner, clothesList);
                    break;
                case 4:
                    printAllClothes(clothesList);
                    break;
                case 5:
                    System.out.println("Завершення роботи програми...");
                    break;
                default:
                    System.out.println("Помилка: такого пункту меню не існує. Спробуйте ще раз.");
            }
        } while (choice != 5);

        scanner.close();
    }

    /**
     * Метод для створення та додавання нового об'єкта Clothes з обробкою винятків.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList список, до якого додається новий об'єкт
     */
    private static void createClothesItem(Scanner scanner, List<Clothes> clothesList) {
        System.out.println("\n--- Створення нового одягу ---");

        try {
            System.out.print("Введіть назву (Name): ");
            String name = scanner.nextLine();

            System.out.print("Введіть розмір (Size): ");
            String size = scanner.nextLine();

            System.out.print("Введіть колір (Color): ");
            String color = scanner.nextLine();

            System.out.print("Введіть ціну (Price): ");
            if (!scanner.hasNextDouble()) {
                System.out.println("Помилка: ціна повинна бути числом.");
                scanner.next();
                return;
            }
            double price = scanner.nextDouble();
            scanner.nextLine();

            Season season = readSeason(scanner);

            Clothes item = new Clothes(name, size, color, price, season);
            clothesList.add(item);
            System.out.println("Успішно створено та додано: " + item);

        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
        }
    }

    /**
     * Метод для створення та додавання нового об'єкта Pants з обробкою винятків.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList список, до якого додається новий об'єкт
     */
    private static void createPantsItem(Scanner scanner, List<Clothes> clothesList) {
        System.out.println("\n--- Створення нових штанів ---");

        try {
            System.out.print("Введіть назву (Name): ");
            String name = scanner.nextLine();

            System.out.print("Введіть розмір (Size): ");
            String size = scanner.nextLine();

            System.out.print("Введіть колір (Color): ");
            String color = scanner.nextLine();

            System.out.print("Введіть ціну (Price): ");
            if (!scanner.hasNextDouble()) {
                System.out.println("Помилка: ціна повинна бути числом.");
                scanner.next();
                return;
            }
            double price = scanner.nextDouble();
            scanner.nextLine();

            Season season = readSeason(scanner);

            System.out.print("Введіть довжину в см (Length): ");
            if (!scanner.hasNextDouble()) {
                System.out.println("Помилка: довжина повинна бути числом.");
                scanner.next();
                return;
            }
            double length = scanner.nextDouble();
            scanner.nextLine();

            Pants item = new Pants(name, size, color, price, season, length);
            clothesList.add(item);
            System.out.println("Успішно створено та додано: " + item);

        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
        }
    }

    /**
     * Метод для створення та додавання нового об'єкта Shirts з обробкою винятків.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList список, до якого додається новий об'єкт
     */
    private static void createShirtsItem(Scanner scanner, List<Clothes> clothesList) {
        System.out.println("\n--- Створення нової сорочки ---");

        try {
            System.out.print("Введіть назву (Name): ");
            String name = scanner.nextLine();

            System.out.print("Введіть розмір (Size): ");
            String size = scanner.nextLine();

            System.out.print("Введіть колір (Color): ");
            String color = scanner.nextLine();

            System.out.print("Введіть ціну (Price): ");
            if (!scanner.hasNextDouble()) {
                System.out.println("Помилка: ціна повинна бути числом.");
                scanner.next();
                return;
            }
            double price = scanner.nextDouble();
            scanner.nextLine();

            Season season = readSeason(scanner);

            System.out.print("Введіть тип коміра (Collar): ");
            String collar = scanner.nextLine();

            Shirts item = new Shirts(name, size, color, price, season, collar);
            clothesList.add(item);
            System.out.println("Успішно створено та додано: " + item);

        } catch (IllegalArgumentException e) {
            System.out.println("Помилка валідації даних: " + e.getMessage());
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