package kharcha;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** All JDBC code is here: it opens connections, creates the tables and runs SQL. */
public class Database {
    private static String file = System.getenv().getOrDefault("KHARCHA_DB", "kharcha.db");

    /** Turns one row of a result into an object. */
    public interface RowReader<T> {
        T read(ResultSet row) throws SQLException;
    }

    public static void useFile(String path) {
        file = path;
    }

    private static Connection connect() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON"); // SQLite needs this on every connection
        }
        return connection;
    }

    /** Runs an INSERT, UPDATE or DELETE and returns how many rows changed. */
    public static int update(String sql, Object... values) throws SQLException {
        try (Connection connection = connect(); PreparedStatement statement = prepare(connection, sql, values)) {
            return statement.executeUpdate();
        }
    }

    /** Runs a SELECT and returns one object for each row. */
    public static <T> List<T> find(String sql, RowReader<T> reader, Object... values) throws SQLException {
        try (Connection connection = connect();
             PreparedStatement statement = prepare(connection, sql, values);
             ResultSet row = statement.executeQuery()) {
            List<T> found = new ArrayList<>();
            while (row.next()) {
                found.add(reader.read(row));
            }
            return found;
        }
    }

    /** The ? marks keep user input separate from the SQL, which stops SQL injection. */
    private static PreparedStatement prepare(Connection connection, String sql, Object... values) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
        return statement;
    }

    /** Money is stored in paise as whole numbers, because decimals like 0.1 are not exact. */
    public static void createTables() throws SQLException {
        update("""
            CREATE TABLE IF NOT EXISTS users (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                name          TEXT NOT NULL,
                email         TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                income        INTEGER NOT NULL DEFAULT 0,
                budget        INTEGER NOT NULL DEFAULT 0
            )""");
        update("""
            CREATE TABLE IF NOT EXISTS categories (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id       INTEGER NOT NULL REFERENCES users (id),
                name          TEXT NOT NULL COLLATE NOCASE,
                monthly_limit INTEGER NOT NULL DEFAULT 0,
                color         TEXT NOT NULL,
                UNIQUE (user_id, name)
            )""");
        update("""
            CREATE TABLE IF NOT EXISTS expenses (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id     INTEGER NOT NULL REFERENCES users (id),
                category_id INTEGER NOT NULL REFERENCES categories (id),
                amount      INTEGER NOT NULL CHECK (amount > 0),
                spent_at    TEXT NOT NULL,
                note        TEXT NOT NULL,
                paid_by     TEXT NOT NULL CHECK (paid_by IN ('UPI', 'Cash', 'Card'))
            )""");
        update("CREATE INDEX IF NOT EXISTS expenses_by_date ON expenses (user_id, spent_at)");
        update("""
            CREATE TABLE IF NOT EXISTS goals (
                id       INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id  INTEGER NOT NULL REFERENCES users (id),
                title    TEXT NOT NULL,
                target   INTEGER NOT NULL CHECK (target > 0),
                saved    INTEGER NOT NULL DEFAULT 0,
                deadline TEXT NOT NULL
            )""");
        update("""
            CREATE TABLE IF NOT EXISTS investments (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id       INTEGER NOT NULL REFERENCES users (id),
                type          TEXT NOT NULL,
                name          TEXT NOT NULL,
                paid          INTEGER NOT NULL CHECK (paid > 0),
                current_value INTEGER NOT NULL,
                value_date    TEXT NOT NULL
            )""");
    }
}
