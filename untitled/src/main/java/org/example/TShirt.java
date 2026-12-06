package org.example;

import java.util.Objects;

/**
 * Клас, що описує футболку. Успадковується від Shirts і додає текст принта.
 */
public class TShirt extends Shirts {
    private String printText;

    /**
     * Конструктор для створення об'єкта TShirt.
     *
     * @param name      назва одягу
     * @param size      розмір
     * @param color     колір
     * @param price     ціна
     * @param season    сезон
     * @param collar    тип коміра
     * @param printText текст або опис принта (не може бути null або пустим)
     * @throws IllegalArgumentException якщо передано некоректні дані
     */
    public TShirt(String name, String size, String color, double price,
                  Season season, String collar, String printText) {
        super(name, size, color, price, season, collar);
        setPrintText(printText);
    }

    /**
     * Повертає текст принта.
     * @return текст принта
     */
    public String getPrintText() {
        return printText;
    }

    /**
     * Встановлює текст принта з перевіркою.
     * @param printText текст принта
     */
    public void setPrintText(String printText) {
        if (printText == null || printText.trim().isEmpty()) {
            throw new IllegalArgumentException("Print text cannot be null or empty.");
        }
        this.printText = printText.trim();
    }

    @Override
    public String toString() {
        return "TShirt{" +
                "name='" + getName() + '\'' +
                ", size='" + getSize() + '\'' +
                ", color='" + getColor() + '\'' +
                ", price=" + getPrice() +
                ", season=" + getSeason().getDisplayName() +
                ", collar='" + getCollar() + '\'' +
                ", printText='" + printText + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        TShirt tShirt = (TShirt) obj;
        return Objects.equals(printText, tShirt.printText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), printText);
    }
}