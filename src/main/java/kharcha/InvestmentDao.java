package kharcha;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Reads and writes the investments table. */
public class InvestmentDao {
    /** A new investment is worth what was paid, until the user updates it. */
    public void add(int userId, String type, String name, long paid, LocalDate today) throws SQLException {
        Database.update("INSERT INTO investments (user_id, type, name, paid, current_value, value_date) VALUES (?, ?, ?, ?, ?, ?)",
                userId, type, name, paid, paid, today.toString());
    }

    public List<Investment> all(int userId) throws SQLException {
        return Database.find("SELECT * FROM investments WHERE user_id = ? ORDER BY id DESC",
                row -> new Investment(row.getInt("id"), row.getString("type"), row.getString("name"), row.getLong("paid"),
                        row.getLong("current_value"), LocalDate.parse(row.getString("value_date"))), userId);
    }

    public void saveValue(int userId, int id, long value, LocalDate today) throws SQLException {
        Web.mustChange(Database.update("UPDATE investments SET current_value = ?, value_date = ? WHERE id = ? AND user_id = ?",
                value, today.toString(), id, userId));
    }

    public void delete(int userId, int id) throws SQLException {
        Web.mustChange(Database.update("DELETE FROM investments WHERE id = ? AND user_id = ?", id, userId));
    }
}
