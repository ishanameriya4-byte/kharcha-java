package kharcha;

import java.sql.SQLException;
import java.util.List;

/** Reads and writes the categories table. Every query also checks the user, so nobody can reach another user's rows. */
public class CategoryDao {
    /** Gives a new user four categories to start with. */
    public void addDefaults(int userId) throws SQLException {
        add(userId, "Food", 0, "#FF6B6B");
        add(userId, "Travel", 0, "#4ECDC4");
        add(userId, "Shopping", 0, "#45B7D1");
        add(userId, "Bills", 0, "#96CEB4");
    }

    public void add(int userId, String name, long limit, String color) throws SQLException {
        checkName(userId, name, 0);
        Database.update("INSERT INTO categories (user_id, name, monthly_limit, color) VALUES (?, ?, ?, ?)",
                userId, name, limit, color);
    }

    public List<Category> all(int userId) throws SQLException {
        return Database.find("SELECT * FROM categories WHERE user_id = ? ORDER BY id",
                row -> new Category(row.getInt("id"), row.getString("name"), row.getLong("monthly_limit"),
                        row.getString("color")), userId);
    }

    public void save(int userId, int id, String name, long limit, String color) throws SQLException {
        checkName(userId, name, id);
        Web.mustChange(Database.update(
                "UPDATE categories SET name = ?, monthly_limit = ?, color = ? WHERE id = ? AND user_id = ?",
                name, limit, color, id, userId));
    }

    public void delete(int userId, int id) throws SQLException {
        int used = Database.find("SELECT COUNT(*) FROM expenses WHERE category_id = ? AND user_id = ?",
                row -> row.getInt(1), id, userId).get(0);
        if (used > 0) {
            throw new IllegalArgumentException("This category has " + used + (used == 1 ? " expense" : " expenses")
                    + ". Rename it, or move them to another category first.");
        }
        Web.mustChange(Database.update("DELETE FROM categories WHERE id = ? AND user_id = ?", id, userId));
    }

    private void checkName(int userId, String name, int exceptId) throws SQLException {
        for (Category category : all(userId)) {
            if (category.id() != exceptId && category.name().equalsIgnoreCase(name)) {
                throw new IllegalArgumentException("You already have this category.");
            }
        }
    }
}
