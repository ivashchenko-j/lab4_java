package org.example;

import java.util.Objects;

/**
 * Клас, що описує джинси. Успадковується від Pants і додає крій.
 */
public class Jeans extends Pants {
    private String fit;

    /**
     * Конструктор для створення об'єкта Jeans.
     *
     * @param name   назва одягу
     * @param size   розмір
     * @param color  колір
     * @param price  ціна
     * @param season сезон
     * @param length довжина в см (має бути більшою за 0)
     * @param fit    крій, наприклад slim або straight (не може бути null або пустим)
     * @throws IllegalArgumentException якщо передано некоректні дані
     */
    public Jeans(String name, String size, String color, double price,
                 Season season, double length, String fit) {
        super(name, size, color, price, season, length);
        setFit(fit);
    }

    /**
     * Повертає крій джинсів.
     * @return крій
     */
    public String getFit() {
        return fit;
    }

    /**
     * Встановлює крій джинсів з перевіркою.
     * @param fit крій
     */
    public void setFit(String fit) {
        if (fit == null || fit.trim().isEmpty()) {
            throw new IllegalArgumentException("Fit cannot be null or empty.");
        }
        this.fit = fit.trim();
    }

    @Override
    public String toString() {
        return "Jeans{" +
                "name='" + getName() + '\'' +
                ", size='" + getSize() + '\'' +
                ", color='" + getColor() + '\'' +
                ", price=" + getPrice() +
                ", season=" + getSeason().getDisplayName() +
                ", length=" + getLength() +
                ", fit='" + fit + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        Jeans jeans = (Jeans) obj;
        return Objects.equals(fit, jeans.fit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), fit);
    }
}