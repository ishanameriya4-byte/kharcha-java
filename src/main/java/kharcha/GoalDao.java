package kharcha;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/** Reads and writes the goals table. */
public class GoalDao {
    public void add(int userId, String title, long target, long saved, LocalDate deadline) throws SQLException {
        Database.update("INSERT INTO goals (user_id, title, target, saved, deadline) VALUES (?, ?, ?, ?, ?)",
                userId, title, target, saved, deadline.toString());
    }

    public List<Goal> all(int userId) throws SQLException {
        return Database.find("SELECT * FROM goals WHERE user_id = ? ORDER BY deadline, id",
                row -> new Goal(row.getInt("id"), row.getString("title"), row.getLong("target"), row.getLong("saved"),
                        LocalDate.parse(row.getString("deadline"))), userId);
    }

    public void addMoney(int userId, int id, long amount) throws SQLException {
        Web.mustChange(Database.update("UPDATE goals SET saved = saved + ? WHERE id = ? AND user_id = ?", amount, id, userId));
    }

    public void delete(int userId, int id) throws SQLException {
        Web.mustChange(Database.update("DELETE FROM goals WHERE id = ? AND user_id = ?", id, userId));
    }
}
