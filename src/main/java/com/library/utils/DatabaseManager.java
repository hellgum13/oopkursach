package main.java.com.library.utils;

import java.sql.*;

public class DatabaseManager {
    // PostgreSQL настройки
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/library_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "13122006";

    private static Connection connection;

    static {
        try {
            // Загружаем драйвер PostgreSQL
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
            createTables();
            System.out.println("Подключение к PostgreSQL успешно");
        } catch (Exception e) {
            System.err.println("Ошибка подключения к PostgreSQL: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createTables() throws SQLException {
        // Используем SERIAL для автоинкремента вместо TEXT PRIMARY KEY
        String createBooksTable = """
            CREATE TABLE IF NOT EXISTS books (
                book_id SERIAL PRIMARY KEY,
                title VARCHAR(500) NOT NULL,
                author VARCHAR(200) NOT NULL,
                genre VARCHAR(100),
                publisher VARCHAR(200),
                year INTEGER NOT NULL,
                isbn VARCHAR(20) UNIQUE,
                total_copies INTEGER DEFAULT 1,
                available_copies INTEGER DEFAULT 1,
                description TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        String createMembersTable = """
            CREATE TABLE IF NOT EXISTS members (
                member_id SERIAL PRIMARY KEY,
                first_name VARCHAR(100) NOT NULL,
                last_name VARCHAR(100) NOT NULL,
                email VARCHAR(255) UNIQUE,
                phone VARCHAR(20),
                address TEXT,
                membership_type VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
                is_active BOOLEAN DEFAULT TRUE,
                registration_date DATE DEFAULT CURRENT_DATE,
                membership_expiry DATE,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        String createLoansTable = """
            CREATE TABLE IF NOT EXISTS loans (
                loan_id SERIAL PRIMARY KEY,
                book_id INTEGER NOT NULL REFERENCES books(book_id) ON DELETE CASCADE,
                member_id INTEGER NOT NULL REFERENCES members(member_id) ON DELETE CASCADE,
                loan_date DATE NOT NULL DEFAULT CURRENT_DATE,
                due_date DATE NOT NULL,
                return_date DATE,
                status VARCHAR(20) DEFAULT 'ACTIVE',
                fine_amount DECIMAL(10, 2) DEFAULT 0.00,
                notes TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createBooksTable);
            stmt.execute(createMembersTable);
            stmt.execute(createLoansTable);
            System.out.println("Таблицы созданы/проверены");
        }
    }

    public static Connection getConnection() throws SQLException {
        // Проверяем, что соединение активно
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL, USER, PASSWORD);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Соединение с БД закрыто");
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при закрытии соединения: " + e.getMessage());
        }
    }

    // Вспомогательные методы для работы с PreparedStatement
    public static void setIntOrNull(PreparedStatement stmt, int parameterIndex, Integer value) throws SQLException {
        if (value == null) {
            stmt.setNull(parameterIndex, Types.INTEGER);
        } else {
            stmt.setInt(parameterIndex, value);
        }
    }

    public static void setStringOrNull(PreparedStatement stmt, int parameterIndex, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            stmt.setNull(parameterIndex, Types.VARCHAR);
        } else {
            stmt.setString(parameterIndex, value);
        }
    }
}