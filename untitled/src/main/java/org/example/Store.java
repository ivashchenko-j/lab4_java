package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Клас-магазин. Агрегує об'єкти ієрархії Clothes та зберігає кількість
 * кожного товару. Кількість i-го товару зберігається в списку quantities
 * під тим самим індексом.
 */
public class Store {
    private final String name;
    private final ArrayList<Clothes> items = new ArrayList<>();
    private final ArrayList<Integer> quantities = new ArrayList<>();

    /**
     * Створює порожній магазин.
     *
     * @param name назва магазину (не може бути null або пустою)
     * @throws IllegalArgumentException якщо назва некоректна
     */
    public Store(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Store name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    /**
     * Повертає назву магазину.
     *
     * @return назва магазину
     */
    public String getName() {
        return name;
    }

    /**
     * Додає товар у магазин. Якщо такий самий товар (за equals) уже є,
     * збільшує його кількість, інакше додає новий товар.
     *
     * @param cl       товар (не може бути null)
     * @param quantity кількість (має бути більшою за 0)
     * @throws IllegalArgumentException якщо товар null або кількість некоректна
     */
    public void addNewClothes(Clothes cl, int quantity) {
        if (cl == null) {
            throw new IllegalArgumentException("Clothes cannot be null.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
        int index = indexOf(cl);
        if (index >= 0) {
            quantities.set(index, quantities.get(index) + quantity);
        } else {
            items.add(cl);
            quantities.add(quantity);
        }
    }

    /**
     * Повертає кількість різних товарів у магазині.
     *
     * @return кількість позицій
     */
    public int getSize() {
        return items.size();
    }

    /**
     * Повертає товар за індексом.
     *
     * @param index індекс
     * @return товар
     */
    public Clothes getItem(int index) {
        return items.get(index);
    }

    /**
     * Повертає кількість товару за індексом.
     *
     * @param index індекс
     * @return кількість
     */
    public int getQuantityAt(int index) {
        return quantities.get(index);
    }

    /**
     * Повертає кількість заданого товару в магазині.
     *
     * @param cl товар
     * @return кількість, або 0 якщо такого товару немає
     */
    public int getQuantity(Clothes cl) {
        int index = indexOf(cl);
        if (index < 0) {
            return 0;
        }
        return quantities.get(index);
    }

    /**
     * Шукає індекс товару в колекції за equals.
     *
     * @param cl товар
     * @return індекс або -1, якщо товару немає
     */
    private int indexOf(Clothes cl) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).equals(cl)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Шукає товари, назва яких містить заданий текст (без урахування регістру).
     * Колекція не змінюється.
     *
     * @param text шуканий текст
     * @return список знайдених товарів (порожній, якщо збігів немає)
     */
    public List<Clothes> searchByName(String text) {
        List<Clothes> result = new ArrayList<>();
        String query = text.trim().toLowerCase();
        for (int i = 0; i < items.size(); i++) {
            Clothes item = items.get(i);
            if (item.getName().toLowerCase().contains(query)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товари за кольором (без урахування регістру).
     * Колекція не змінюється.
     *
     * @param color шуканий колір
     * @return список знайдених товарів (порожній, якщо збігів немає)
     */
    public List<Clothes> searchByColor(String color) {
        List<Clothes> result = new ArrayList<>();
        String query = color.trim();
        for (int i = 0; i < items.size(); i++) {
            Clothes item = items.get(i);
            if (item.getColor().equalsIgnoreCase(query)) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товари за сезоном. Колекція не змінюється.
     *
     * @param season шуканий сезон
     * @return список знайдених товарів (порожній, якщо збігів немає)
     */
    public List<Clothes> searchBySeason(Season season) {
        List<Clothes> result = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Clothes item = items.get(i);
            if (item.getSeason() == season) {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * Шукає товари, ціна яких лежить у заданому діапазоні (включно з межами).
     * Колекція не змінюється.
     *
     * @param min мінімальна ціна
     * @param max максимальна ціна
     * @return список знайдених товарів (порожній, якщо збігів немає)
     */
    public List<Clothes> searchByPrice(double min, double max) {
        List<Clothes> result = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Clothes item = items.get(i);
            if (item.getPrice() >= min && item.getPrice() <= max) {
                result.add(item);
            }
        }
        return result;
    }
}