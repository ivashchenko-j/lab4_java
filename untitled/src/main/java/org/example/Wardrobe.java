package org.example;

import java.util.ArrayList;

/**
 * Клас-гардероб, який агрегує об'єкти Clothes.
 */
public class Wardrobe {
    private final String owner;
    private final ArrayList<Clothes> items = new ArrayList<>();

    /**
     * Створює гардероб.
     *
     * @param owner власник (не може бути null або пустим)
     * @throws IllegalArgumentException якщо власник некоректний
     */
    public Wardrobe(String owner) {
        if (owner == null || owner.trim().isEmpty()) {
            throw new IllegalArgumentException("Owner cannot be null or empty.");
        }
        this.owner = owner.trim();
    }

    /**
     * Додає одяг до гардероба.
     *
     * @param clothes одяг (не може бути null)
     * @throws IllegalArgumentException якщо clothes дорівнює null
     */
    public void addItem(Clothes clothes) {
        if (clothes == null) {
            throw new IllegalArgumentException("Clothes cannot be null.");
        }
        items.add(clothes);
    }

    /**
     * Повертає кількість речей у гардеробі.
     *
     * @return кількість речей
     */
    public int getItemsCount() {
        return items.size();
    }

    /**
     * Обчислює загальну вартість усіх речей.
     *
     * @return сумарна ціна
     */
    public double getTotalPrice() {
        double total = 0;
        for (Clothes c : items) {
            total += c.getPrice();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Wardrobe of " + owner + ":\n");
        for (Clothes c : items) {
            sb.append("  ").append(c).append("\n");
        }
        return sb.toString();
    }
}