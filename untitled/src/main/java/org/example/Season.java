package org.example;

/**
 * Перерахування сезонів, для яких призначений одяг.
 */
public enum Season {
    SPRING("Весна"),
    SUMMER("Літо"),
    AUTUMN("Осінь"),
    WINTER("Зима"),
    ALL_SEASON("Всесезонний");

    private final String displayName;

    /**
     * Конструктор елемента перерахування.
     *
     * @param displayName назва сезону для виводу
     */
    Season(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Повертає назву сезону для виводу.
     *
     * @return назва сезону
     */
    public String getDisplayName() {
        return displayName;
    }
}