package com.fooddelivery.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {}
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/food_delivery");
        String user = System.getenv().getOrDefault("DB_USER", "postgres");
        String password = System.getenv("DB_PASSWORD");
        if (password == null || password.isBlank())
            throw new SQLException("Не задан DB_PASSWORD. Укажите пароль PostgreSQL в переменных окружения запуска.");
        return DriverManager.getConnection(url, user, password);
    }
}
