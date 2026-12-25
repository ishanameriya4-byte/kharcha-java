package kharcha;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads and writes the expenses table. */
public class ExpenseDao {
    private static final String SELECT = """
            SELECT e.*, c.name AS category
            FROM expenses e JOIN categories c ON c.id = e.category_id
            """;

    public void add(int userId, int categoryId, long amount, LocalDateTime time, String note, String paidBy)
            throws SQLException {
        checkCategory(userId, categoryId);
        Database.update("INSERT INTO expenses (user_id, category_id, amount, spent_at, note, paid_by) VALUES (?, ?, ?, ?, ?, ?)",
                userId, categoryId, amount, time.toString(), note, paidBy);
    }

    public void save(int userId, int id, int categoryId, long amount, LocalDateTime time, String note, String paidBy)
            throws SQLException {
        checkCategory(userId, categoryId);
        Web.mustChange(Database.update("""
                UPDATE expenses SET category_id = ?, amount = ?, spent_at = ?, note = ?, paid_by = ?
                WHERE id = ? AND user_id = ?""", categoryId, amount, time.toString(), note, paidBy, id, userId));
    }

    public void delete(int userId, int id) throws SQLException {
        Web.mustChange(Database.update("DELETE FROM expenses WHERE id = ? AND user_id = ?", id, userId));
    }

    /** Null if there is no such expense, or if it belongs to someone else. */
    public Expense findById(int userId, int id) throws SQLException {
        List<Expense> found = Database.find(SELECT + "WHERE e.id = ? AND e.user_id = ?", ExpenseDao::read, id, userId);
        return found.isEmpty() ? null : found.get(0);
    }

    /** Newest first. An empty month or search, or category 0, means no filter. */
    public List<Expense> search(int userId, String month, int categoryId, String words) throws SQLException {
        return Database.find(SELECT + """
                WHERE e.user_id = ?
                  AND (? = '' OR substr(e.spent_at, 1, 7) = ?)
                  AND (? = 0 OR e.category_id = ?)
                  AND (? = '' OR instr(lower(e.note), lower(?)) > 0)
                ORDER BY e.spent_at DESC, e.id DESC""", ExpenseDao::read,
                userId, month, month, categoryId, categoryId, words, words);
    }

    /** The months that have expenses, newest first. */
    public List<String> months(int userId) throws SQLException {
        return Database.find("SELECT DISTINCT substr(spent_at, 1, 7) FROM expenses WHERE user_id = ? ORDER BY 1 DESC",
                row -> row.getString(1), userId);
    }

    public long spentIn(int userId, YearMonth month) throws SQLException {
        return total(userId, month.toString());
    }

    public long spentOn(int userId, LocalDate day) throws SQLException {
        return total(userId, day.toString());
    }

    /** Dates are stored like 2026-12-25T18:30, so the start of the text is the month or the day. */
    private long total(int userId, String start) throws SQLException {
        return Database.find("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE user_id = ? AND spent_at LIKE ?",
                row -> row.getLong(1), userId, start + "%").get(0);
    }

    /** Totals for this month and the five before it, oldest first. */
    public Map<YearMonth, Long> lastSixMonths(int userId, YearMonth month) throws SQLException {
        Map<YearMonth, Long> totals = new LinkedHashMap<>();
        for (int back = 5; back >= 0; back--) {
            totals.put(month.minusMonths(back), spentIn(userId, month.minusMonths(back)));
        }
        return totals;
    }

    /** Highest spending first. */
    public List<CategoryTotal> byCategory(int userId, YearMonth month) throws SQLException {
        return Database.find("""
                SELECT c.name, c.color, c.monthly_limit, SUM(e.amount) AS spent
                FROM expenses e JOIN categories c ON c.id = e.category_id
                WHERE e.user_id = ? AND e.spent_at LIKE ?
                GROUP BY c.id ORDER BY spent DESC""",
                row -> new CategoryTotal(row.getString("name"), row.getString("color"), row.getLong("monthly_limit"),
                        row.getLong("spent")), userId, month + "%");
    }

    private void checkCategory(int userId, int categoryId) throws SQLException {
        if (Database.find("SELECT id FROM categories WHERE id = ? AND user_id = ?", row -> row.getInt(1),
                categoryId, userId).isEmpty()) {
            throw new IllegalArgumentException("Choose one of your categories.");
        }
    }

    private static Expense read(ResultSet row) throws SQLException {
        return new Expense(row.getInt("id"), row.getInt("category_id"), row.getString("category"), row.getLong("amount"),
                LocalDateTime.parse(row.getString("spent_at")), row.getString("note"), row.getString("paid_by"));
    }
}
