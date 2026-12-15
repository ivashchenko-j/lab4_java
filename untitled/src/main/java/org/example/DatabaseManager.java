package org.example;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Properties;

/**
 * Клас для роботи з базою даних PostgreSQL через JDBC.
 * Параметри підключення зчитуються з конфігураційного файлу.
 * Усі об'єкти ієрархії Clothes зберігаються в одній таблиці clothes,
 * тип об'єкта визначається полем type.
 */
public class DatabaseManager {
    private static final String INSERT_SQL =
            "INSERT INTO clothes (type, name, size, color, price, season, "
                    + "length, collar, fit, print_text, quantity) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private Connection connection;

    /**
     * Створює менеджер і підключається до БД за параметрами з конфігураційного файлу.
     * Якщо підключитися не вдалося, повідомлення про помилку виводиться,
     * а програма продовжує працювати без збереження в БД.
     *
     * @param configPath шлях до конфігураційного файлу (null, якщо не передано)
     */
    public DatabaseManager(String configPath) {
        if (configPath == null) {
            System.out.println("Шлях до конфігураційного файлу не передано. "
                    + "Збереження в БД вимкнено.");
            return;
        }
        try {
            Properties props = loadProperties(configPath);
            String url = getRequired(props, "db.url");
            String user = getRequired(props, "db.user");
            String password = getRequired(props, "db.password");
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Підключено до бази даних.");
        } catch (IOException e) {
            System.out.println("Помилка читання конфігурації: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Помилка конфігурації: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Помилка підключення до БД: " + e.getMessage());
        }
        if (connection == null) {
            System.out.println("Збереження в БД вимкнено.");
        }
    }

    /**
     * Перевіряє, чи встановлено підключення до БД.
     *
     * @return true, якщо підключення активне
     */
    public boolean isConnected() {
        return connection != null;
    }

    /**
     * Зберігає товар у таблицю clothes запитом INSERT (PreparedStatement).
     * Значення поля type береться з назви класу об'єкта.
     * Якщо підключення немає або виникла помилка SQL, виводиться повідомлення.
     *
     * @param c        товар
     * @param quantity кількість
     */
    public void insertClothes(Clothes c, int quantity) {
        if (connection == null) {
            System.out.println("БД недоступна: об'єкт у таблицю не записано.");
            return;
        }
        try (PreparedStatement ps = connection.prepareStatement(INSERT_SQL)) {
            ps.setString(1, c.getClass().getSimpleName());
            ps.setString(2, c.getName());
            ps.setString(3, c.getSize());
            ps.setString(4, c.getColor());
            ps.setDouble(5, c.getPrice());
            ps.setString(6, c.getSeason().name());

            if (c instanceof Pants) {
                ps.setDouble(7, ((Pants) c).getLength());
            } else {
                ps.setNull(7, Types.DOUBLE);
            }
            if (c instanceof Shirts) {
                ps.setString(8, ((Shirts) c).getCollar());
            } else {
                ps.setNull(8, Types.VARCHAR);
            }
            if (c instanceof Jeans) {
                ps.setString(9, ((Jeans) c).getFit());
            } else {
                ps.setNull(9, Types.VARCHAR);
            }
            if (c instanceof TShirt) {
                ps.setString(10, ((TShirt) c).getPrintText());
            } else {
                ps.setNull(10, Types.VARCHAR);
            }
            ps.setInt(11, quantity);

            ps.executeUpdate();
            System.out.println("Запис додано в БД (type = "
                    + c.getClass().getSimpleName() + ").");
        } catch (SQLException e) {
            System.out.println("Помилка виконання SQL: " + e.getMessage());
        }
    }

    /**
     * Закриває підключення до БД.
     */
    public void close() {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
            System.out.println("Підключення до БД закрито.");
        } catch (SQLException e) {
            System.out.println("Помилка закриття підключення: " + e.getMessage());
        }
    }

    /**
     * Зчитує параметри з файлу конфігурації.
     *
     * @param path шлях до файлу
     * @return завантажені параметри
     * @throws IOException якщо файл не вдалося прочитати
     */
    private static Properties loadProperties(String path) throws IOException {
        Properties props = new Properties();
        try (Reader reader = new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        return props;
    }

    /**
     * Повертає обов'язковий параметр конфігурації.
     *
     * @param props параметри
     * @param key   назва параметра
     * @return значення параметра
     * @throws IllegalArgumentException якщо параметра немає або він порожній
     */
    private static String getRequired(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("у файлі відсутній параметр '" + key + "'");
        }
        return value.trim();
    }
}