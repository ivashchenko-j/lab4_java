package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Клас для зчитування та запису об'єктів ієрархії Clothes у JSON-файл.
 * Поле "type" кожного об'єкта визначає, який клас потрібно створити.
 */
public class JsonManager {

    /**
     * Зчитує об'єкти з JSON-файлу. Некоректні елементи пропускаються з повідомленням.
     * Якщо файл не існує або пошкоджений, повертається порожній список.
     *
     * @param fileName ім'я файлу
     * @return список створених об'єктів
     */
    public static ArrayList<Clothes> load(String fileName) {
        ArrayList<Clothes> list = new ArrayList<>();
        try (Reader reader = new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (root.isJsonNull()) {
                System.out.println("Файл " + fileName + " порожній.");
                return list;
            }
            if (!root.isJsonArray()) {
                System.out.println("Помилка: корінь JSON має бути масивом.");
                return list;
            }
            JsonArray array = root.getAsJsonArray();
            for (int i = 0; i < array.size(); i++) {
                try {
                    list.add(parseObject(array.get(i)));
                } catch (IllegalArgumentException e) {
                    System.out.println("Елемент " + (i + 1) + " пропущено: " + e.getMessage());
                }
            }
            System.out.println("З файлу " + fileName + " зчитано об'єктів: " + list.size());
        } catch (FileNotFoundException e) {
            System.out.println("Файл " + fileName + " не знайдено. Починаємо з порожнього списку.");
        } catch (JsonParseException e) {
            System.out.println("Помилка обробки JSON: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Помилка читання файлу: " + e.getMessage());
        }
        return list;
    }

    /**
     * Записує всі об'єкти списку у JSON-файл (попередній вміст замінюється).
     *
     * @param list     список об'єктів
     * @param fileName ім'я файлу
     */
    public static void save(List<Clothes> list, String fileName) {
        JsonArray array = new JsonArray();
        for (int i = 0; i < list.size(); i++) {
            array.add(toJson(list.get(i)));
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(fileName), StandardCharsets.UTF_8)) {
            gson.toJson(array, writer);
            System.out.println("Дані збережено у файл " + fileName
                    + " (об'єктів: " + list.size() + ").");
        } catch (IOException e) {
            System.out.println("Помилка запису у файл: " + e.getMessage());
        }
    }

    /**
     * Перетворює об'єкт ієрархії на JSON-об'єкт з полем "type".
     *
     * @param c об'єкт ієрархії Clothes
     * @return JSON-об'єкт
     */
    private static JsonObject toJson(Clothes c) {
        JsonObject o = new JsonObject();
        o.addProperty("type", c.getClass().getSimpleName());
        o.addProperty("name", c.getName());
        o.addProperty("size", c.getSize());
        o.addProperty("color", c.getColor());
        o.addProperty("price", c.getPrice());
        o.addProperty("season", c.getSeason().name());

        if (c instanceof Pants) {
            o.addProperty("length", ((Pants) c).getLength());
        }
        if (c instanceof Jeans) {
            o.addProperty("fit", ((Jeans) c).getFit());
        }
        if (c instanceof Shirts) {
            o.addProperty("collar", ((Shirts) c).getCollar());
        }
        if (c instanceof TShirt) {
            o.addProperty("printText", ((TShirt) c).getPrintText());
        }
        return o;
    }

    /**
     * Створює об'єкт за JSON-елементом.
     *
     * @param element JSON-елемент
     * @return створений об'єкт
     * @throws IllegalArgumentException якщо елемент має некоректний формат або дані
     */
    private static Clothes parseObject(JsonElement element) {
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("елемент не є об'єктом");
        }
        JsonObject o = element.getAsJsonObject();

        String type = getString(o, "type");
        String name = getString(o, "name");
        String size = getString(o, "size");
        String color = getString(o, "color");
        double price = getDouble(o, "price");
        Season season = getSeason(o, "season");

        switch (type) {
            case "Clothes":
                return new Clothes(name, size, color, price, season);
            case "Pants":
                return new Pants(name, size, color, price, season, getDouble(o, "length"));
            case "Shirts":
                return new Shirts(name, size, color, price, season, getString(o, "collar"));
            case "Jeans":
                return new Jeans(name, size, color, price, season,
                        getDouble(o, "length"), getString(o, "fit"));
            case "TShirt":
                return new TShirt(name, size, color, price, season,
                        getString(o, "collar"), getString(o, "printText"));
            default:
                throw new IllegalArgumentException("невідомий тип '" + type + "'");
        }
    }

    /**
     * Повертає текстове поле JSON-об'єкта.
     *
     * @param o   JSON-об'єкт
     * @param key назва поля
     * @return значення поля
     * @throws IllegalArgumentException якщо поля немає або воно не є простим значенням
     */
    private static String getString(JsonObject o, String key) {
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonPrimitive()) {
            throw new IllegalArgumentException("відсутнє або некоректне поле '" + key + "'");
        }
        return e.getAsString();
    }

    /**
     * Повертає числове поле JSON-об'єкта.
     *
     * @param o   JSON-об'єкт
     * @param key назва поля
     * @return значення поля
     * @throws IllegalArgumentException якщо поля немає або воно не є числом
     */
    private static double getDouble(JsonObject o, String key) {
        String text = getString(o, key);
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("поле '" + key + "' не є числом: '" + text + "'");
        }
    }

    /**
     * Повертає сезон з JSON-об'єкта.
     *
     * @param o   JSON-об'єкт
     * @param key назва поля
     * @return сезон
     * @throws IllegalArgumentException якщо такого сезону немає
     */
    private static Season getSeason(JsonObject o, String key) {
        String text = getString(o, key);
        try {
            return Season.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("невідомий сезон '" + text + "'");
        }
    }
}