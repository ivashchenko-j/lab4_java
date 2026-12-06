package org.example;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Головний клас програми з консольним меню для управління колекцією об'єктів Clothes.
 */
public class Main {

    /**
     * Точка входу в програму.
     *
     * @param args аргументи командного рядка (не використовуються)
     */
    public static void main(String[] args) {
        System.out.println("=== Практична робота №6 ===");
        System.out.println("Класи, статичні члени, агрегація, enum");
        System.out.println("Предметна область: Одяг");

        Scanner scanner = new Scanner(System.in);
        List<Clothes> clothesList = new ArrayList<>();
        int choice = 0;

        do {
            System.out.println("\n--- CONSOLE MENU ---");
            System.out.println("1. Створити новий об’єкт");
            System.out.println("2. Вивести інформацію про всі об’єкти");
            System.out.println("3. Створити копію об’єкта (конструктор копіювання)");
            System.out.println("4. Показати кількість створених об’єктів (static)");
            System.out.println("5. Показати гардероб (агрегація)");
            System.out.println("6. Завершити роботу");
            System.out.print("Оберіть пункт меню (1-6): ");

            if (!scanner.hasNextInt()) {
                System.out.println("Помилка: введіть ціле число від 1 до 6.");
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
                    printAllClothes(clothesList);
                    break;
                case 3:
                    copyClothesItem(scanner, clothesList);
                    break;
                case 4:
                    System.out.println("Створено об'єктів Clothes: " + Clothes.getCount());
                    break;
                case 5:
                    showWardrobe(clothesList);
                    break;
                case 6:
                    System.out.println("Завершення роботи програми...");
                    break;
                default:
                    System.out.println("Помилка: такого пункту меню не існує. Спробуйте ще раз.");
            }
        } while (choice != 6);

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
     * Створює копію вибраного об'єкта за допомогою конструктора копіювання.
     *
     * @param scanner     сканер для зчитування вводу
     * @param clothesList список об'єктів
     */
    private static void copyClothesItem(Scanner scanner, List<Clothes> clothesList) {
        System.out.println("\n--- Копіювання одягу ---");
        if (clothesList.isEmpty()) {
            System.out.println("Список порожній, копіювати нічого.");
            return;
        }
        printAllClothes(clothesList);
        System.out.print("Введіть номер об'єкта для копіювання: ");
        if (!scanner.hasNextInt()) {
            System.out.println("Помилка: введіть ціле число.");
            scanner.next();
            return;
        }
        int n = scanner.nextInt();
        scanner.nextLine();
        if (n < 1 || n > clothesList.size()) {
            System.out.println("Помилка: номер поза діапазоном.");
            return;
        }
        Clothes original = clothesList.get(n - 1);
        Clothes copy = new Clothes(original);
        clothesList.add(copy);
        System.out.println("Копію створено: " + copy);
        System.out.println("equals: " + original.equals(copy) + ", ==: " + (original == copy));
    }

    /**
     * Демонструє агрегацію: формує гардероб з усіх об'єктів списку.
     *
     * @param clothesList список об'єктів
     */
    private static void showWardrobe(List<Clothes> clothesList) {
        System.out.println("\n--- Гардероб ---");
        Wardrobe wardrobe = new Wardrobe("Студент");
        for (int i = 0; i < clothesList.size(); i++) {
            wardrobe.addItem(clothesList.get(i));
        }
        System.out.print(wardrobe);
        System.out.println("Речей: " + wardrobe.getItemsCount());
        System.out.println("Загальна вартість: " + wardrobe.getTotalPrice());
    }

    /**
     * Виводить список усіх створених об'єктів.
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
            System.out.println((i + 1) + ". " + clothesList.get(i).toString());
        }
    }
}