package kharcha;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Reads and writes the users table. */
public class UserDao {
    public void add(String name, String email, String password) throws SQLException {
        Database.update("INSERT INTO users (name, email, password_hash) VALUES (?, ?, ?)",
                name, email, Passwords.hash(password));
    }

    public User findByEmail(String email) throws SQLException {
        return first(Database.find("SELECT * FROM users WHERE email = ?", UserDao::read, email));
    }

    public User findById(int id) throws SQLException {
        return first(Database.find("SELECT * FROM users WHERE id = ?", UserDao::read, id));
    }

    public void saveProfile(int id, String name, long income, long budget) throws SQLException {
        Database.update("UPDATE users SET name = ?, income = ?, budget = ? WHERE id = ?", name, income, budget, id);
    }

    public void savePassword(int id, String password) throws SQLException {
        Database.update("UPDATE users SET password_hash = ? WHERE id = ?", Passwords.hash(password), id);
    }

    private static User read(ResultSet row) throws SQLException {
        return new User(row.getInt("id"), row.getString("name"), row.getString("email"),
                row.getString("password_hash"), row.getLong("income"), row.getLong("budget"));
    }

    private static User first(List<User> users) {
        return users.isEmpty() ? null : users.get(0);
    }
}
