package org.example;

import java.util.Objects;

/**
 * Клас, що описує одяг з атрибутами: назва, розмір, колір, ціна та сезон.
 * Містить перевірки коректності вхідних даних у конструкторах та сетерах.
 */
public class Clothes {
    /** Кількість створених об'єктів класу. */
    private static int count = 0;

    private String name;
    private String size;
    private String color;
    private double price;
    private Season season;

    /**
     * Конструктор для створення об'єкта Clothes із сезоном за замовчуванням (ALL_SEASON).
     *
     * @param name  назва одягу (не може бути null або пустою)
     * @param size  розмір (не може бути null або пустим)
     * @param color колір (не може бути null або пустим)
     * @param price ціна (не може бути від'ємною)
     * @throws IllegalArgumentException якщо передано некоректні дані
     */
    public Clothes(String name, String size, String color, double price) {
        this(name, size, color, price, Season.ALL_SEASON);
    }

    /**
     * Конструктор для створення об'єкта Clothes із вказаним сезоном.
     *
     * @param name   назва одягу (не може бути null або пустою)
     * @param size   розмір (не може бути null або пустим)
     * @param color  колір (не може бути null або пустим)
     * @param price  ціна (не може бути від'ємною)
     * @param season сезон (не може бути null)
     * @throws IllegalArgumentException якщо передано некоректні дані
     */
    public Clothes(String name, String size, String color, double price, Season season) {
        setName(name);
        setSize(size);
        setColor(color);
        setPrice(price);
        setSeason(season);
        count++;
    }

    /**
     * Конструктор копіювання.
     *
     * @param other об'єкт, який копіюється (не може бути null)
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    public Clothes(Clothes other) {
        this(checkNotNull(other).name, other.size, other.color, other.price, other.season);
    }

    /**
     * Перевіряє, що об'єкт для копіювання не null.
     *
     * @param other об'єкт для перевірки
     * @return той самий об'єкт
     * @throws IllegalArgumentException якщо other дорівнює null
     */
    private static Clothes checkNotNull(Clothes other) {
        if (other == null) {
            throw new IllegalArgumentException("Object to copy cannot be null.");
        }
        return other;
    }

    /**
     * Повертає кількість створених об'єктів класу Clothes.
     *
     * @return кількість об'єктів
     */
    public static int getCount() {
        return count;
    }

    /**
     * Повертає назву одягу.
     * @return назва
     */
    public String getName() {
        return name;
    }

    /**
     * Встановлює назву одягу з перевіркою.
     * @param name назва
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    /**
     * Повертає розмір одягу.
     * @return розмір
     */
    public String getSize() {
        return size;
    }

    /**
     * Встановлює розмір одягу з перевіркою.
     * @param size розмір
     */
    public void setSize(String size) {
        if (size == null || size.trim().isEmpty()) {
            throw new IllegalArgumentException("Size cannot be null or empty.");
        }
        this.size = size.trim();
    }

    /**
     * Повертає колір одягу.
     * @return колір
     */
    public String getColor() {
        return color;
    }

    /**
     * Встановлює колір одягу з перевіркою.
     * @param color колір
     */
    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Color cannot be null or empty.");
        }
        this.color = color.trim();
    }

    /**
     * Повертає ціну одягу.
     * @return ціна
     */
    public double getPrice() {
        return price;
    }

    /**
     * Встановлює ціну одягу з перевіркою.
     * @param price ціна
     */
    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.price = price;
    }

    /**
     * Повертає сезон одягу.
     * @return сезон
     */
    public Season getSeason() {
        return season;
    }

    /**
     * Встановлює сезон одягу з перевіркою.
     * @param season сезон
     */
    public void setSeason(Season season) {
        if (season == null) {
            throw new IllegalArgumentException("Season cannot be null.");
        }
        this.season = season;
    }

    @Override
    public String toString() {
        return "Clothes{" +
                "name='" + name + '\'' +
                ", size='" + size + '\'' +
                ", color='" + color + '\'' +
                ", price=" + price +
                ", season=" + season.getDisplayName() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Clothes clothes)) return false;
        return Double.compare(price, clothes.price) == 0
                && Objects.equals(name, clothes.name)
                && Objects.equals(size, clothes.size)
                && Objects.equals(color, clothes.color)
                && season == clothes.season;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, size, color, price, season);
    }
}