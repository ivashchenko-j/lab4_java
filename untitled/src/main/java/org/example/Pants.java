package org.example;

import java.util.Objects;

/**
 * Клас, що описує штани. Успадковується від Clothes і додає довжину.
 */
public class Pants extends Clothes {
    private double length;

    /**
     * Конструктор для створення об'єкта Pants.
     *
     * @param name   назва одягу
     * @param size   розмір
     * @param color  колір
     * @param price  ціна
     * @param season сезон
     * @param length довжина в см (має бути більшою за 0)
     * @throws IllegalArgumentException якщо передано некоректні дані
     */
    public Pants(String name, String size, String color, double price, Season season, double length) {
        super(name, size, color, price, season);
        setLength(length);
    }

    /**
     * Повертає довжину штанів.
     * @return довжина в см
     */
    public double getLength() {
        return length;
    }

    /**
     * Встановлює довжину штанів з перевіркою.
     * @param length довжина в см (має бути більшою за 0)
     */
    public void setLength(double length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Length must be greater than 0.");
        }
        this.length = length;
    }

    @Override
    public String toString() {
        return "Pants{" +
                "name='" + getName() + '\'' +
                ", size='" + getSize() + '\'' +
                ", color='" + getColor() + '\'' +
                ", price=" + getPrice() +
                ", season=" + getSeason().getDisplayName() +
                ", length=" + length +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) return false;
        Pants pants = (Pants) obj;
        return Double.compare(length, pants.length) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), length);
    }
}