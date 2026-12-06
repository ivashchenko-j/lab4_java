package org.example;

import java.util.Objects;

/**
 * Клас, що описує сорочки. Успадковується від Clothes і додає тип коміра.
 */
public class Shirts extends Clothes {
    private String collar;

    /**
     * Конструктор для створення об'єкта Shirts.
     *
     * @param name   назва одягу
     * @param size   розмір
     * @param color  колір
     * @param price  ціна
     * @param season сезон
     * @param collar тип коміра (не може бути null або пустим)
     * @throws IllegalArgumentException якщо передано некоректні дані
     */
    public Shirts(String name, String size, String color, double price, Season season, String collar) {
        super(name, size, color, price, season);
        setCollar(collar);
    }

    /**
     * Повертає тип коміра.
     * @return тип коміра
     */
    public String getCollar() {
        return collar;
    }

    /**
     * Встановлює тип коміра з перевіркою.
     * @param collar тип коміра
     */
    public void setCollar(String collar) {
        if (collar == null || collar.trim().isEmpty()) {
            throw new IllegalArgumentException("Collar cannot be null or empty.");
        }
        this.collar = collar.trim();
    }

    @Override
    public String toString() {
        return "Shirts{" +
                "name='" + getName() + '\'' +
                ", size='" + getSize() + '\'' +
                ", color='" + getColor() + '\'' +
                ", price=" + getPrice() +
                ", season=" + getSeason().getDisplayName() +
                ", collar='" + collar + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        Shirts shirts = (Shirts) obj;
        return Objects.equals(collar, shirts.collar);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), collar);
    }
}