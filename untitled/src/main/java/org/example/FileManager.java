package org.example;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Клас для зчитування та запису товарів магазину у текстовий файл.
 * Формат: один товар на рядок, поля розділені символом ';',
 * перше поле - назва класу, останнє - кількість товару.
 */
public class FileManager {
    private static final String SEPARATOR = ";";

    /**
     * Зчитує товари з файлу та додає їх у магазин методом addNewClothes.
     * Некоректні рядки пропускаються з повідомленням.
     * Якщо файл не існує, магазин залишається порожнім.
     *
     * @param fileName ім'я файлу
     * @param store    магазин, до якого додаються товари
     */
    public static void load(String fileName, Store store) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            int loaded = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    int cut = line.lastIndexOf(SEPARATOR);
                    if (cut < 0) {
                        throw new IllegalArgumentException("рядок не містить кількості");
                    }
                    Clothes item = parseLine(line.substring(0, cut));
                    int quantity = parseQuantity(line.substring(cut + 1));
                    store.addNewClothes(item, quantity);
                    loaded++;
                } catch (IllegalArgumentException e) {
                    System.out.println("Рядок " + lineNumber + " пропущено: " + e.getMessage());
                }
            }
            System.out.println("З файлу " + fileName + " зчитано рядків: " + loaded
                    + ", різних товарів у магазині: " + store.getSize());
        } catch (FileNotFoundException e) {
            System.out.println("Файл " + fileName + " не знайдено. Магазин порожній.");
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        }
    }

    /**
     * Записує всі товари магазину у файл (попередній вміст файлу замінюється).
     *
     * @param store    магазин
     * @param fileName ім'я файлу
     */
    public static void save(Store store, String fileName) {
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8))) {
            for (int i = 0; i < store.getSize(); i++) {
                writer.println(toLine(store.getItem(i)) + SEPARATOR + store.getQuantityAt(i));
            }
            System.out.println("Дані збережено у файл " + fileName
                    + " (різних товарів: " + store.getSize() + ").");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл: " + e.getMessage());
        }
    }

    /**
     * Перетворює об'єкт на рядок для запису у файл (без кількості).
     *
     * @param c об'єкт ієрархії Clothes
     * @return рядок у форматі файлу
     */
    private static String toLine(Clothes c) {
        String line = c.getClass().getSimpleName()
                + SEPARATOR + clean(c.getName())
                + SEPARATOR + clean(c.getSize())
                + SEPARATOR + clean(c.getColor())
                + SEPARATOR + c.getPrice()
                + SEPARATOR + c.getSeason().name();

        if (c instanceof Jeans) {
            Jeans j = (Jeans) c;
            line += SEPARATOR + j.getLength() + SEPARATOR + clean(j.getFit());
        } else if (c instanceof TShirt) {
            TShirt t = (TShirt) c;
            line += SEPARATOR + clean(t.getCollar()) + SEPARATOR + clean(t.getPrintText());
        } else if (c instanceof Pants) {
            line += SEPARATOR + ((Pants) c).getLength();
        } else if (c instanceof Shirts) {
            line += SEPARATOR + clean(((Shirts) c).getCollar());
        }
        return line;
    }

    /**
     * Створює об'єкт за рядком файлу (без кількості).
     *
     * @param line рядок файлу
     * @return створений об'єкт
     * @throws IllegalArgumentException якщо рядок має некоректний формат або дані
     */
    private static Clothes parseLine(String line) {
        String[] p = line.split(SEPARATOR, -1);
        String type = p[0].trim();

        int expected = expectedFields(type);
        if (p.length != expected) {
            throw new IllegalArgumentException("очікувалось полів: " + expected
                    + " (+ кількість), знайдено: " + p.length);
        }

        String name = p[1];
        String size = p[2];
        String color = p[3];
        double price = parseDouble(p[4], "ціна");
        Season season = parseSeason(p[5]);

        switch (type) {
            case "Clothes":
                return new Clothes(name, size, color, price, season);
            case "Pants":
                return new Pants(name, size, color, price, season,
                        parseDouble(p[6], "довжина"));
            case "Shirts":
                return new Shirts(name, size, color, price, season, p[6]);
            case "Jeans":
                return new Jeans(name, size, color, price, season,
                        parseDouble(p[6], "довжина"), p[7]);
            default:
                return new TShirt(name, size, color, price, season, p[6], p[7]);
        }
    }

    /**
     * Повертає очікувану кількість полів у рядку (без кількості) для вказаного типу.
     *
     * @param type назва класу
     * @return кількість полів
     * @throws IllegalArgumentException якщо тип невідомий
     */
    private static int expectedFields(String type) {
        switch (type) {
            case "Clothes":
                return 6;
            case "Pants":
            case "Shirts":
                return 7;
            case "Jeans":
            case "TShirt":
                return 8;
            default:
                throw new IllegalArgumentException("невідомий тип '" + type + "'");
        }
    }

    /**
     * Перетворює текст на кількість товару.
     *
     * @param text текст
     * @return кількість
     * @throws IllegalArgumentException якщо текст не є цілим числом
     */
    private static int parseQuantity(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("кількість не є цілим числом: '" + text + "'");
        }
    }

    /**
     * Перетворює текст на число з зрозумілим повідомленням про помилку.
     *
     * @param text  текст
     * @param field назва поля для повідомлення
     * @return число
     * @throws IllegalArgumentException якщо текст не є числом
     */
    private static double parseDouble(String text, String field) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("поле '" + field + "' не є числом: '" + text + "'");
        }
    }

    /**
     * Перетворює текст на значення перерахування Season.
     *
     * @param text текст (ім'я константи)
     * @return сезон
     * @throws IllegalArgumentException якщо такого сезону немає
     */
    private static Season parseSeason(String text) {
        try {
            return Season.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("невідомий сезон '" + text + "'");
        }
    }

    /**
     * Замінює роздільник у тексті, щоб він не зламав структуру рядка файлу.
     *
     * @param text текстове поле
     * @return текст без символу ';'
     */
    private static String clean(String text) {
        return text.replace(SEPARATOR, ",");
    }
}