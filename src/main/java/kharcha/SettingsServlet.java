package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Profile, categories and password. */
@WebServlet("/settings")
public class SettingsServlet extends PageServlet {
    private final UserDao users = new UserDao();
    private final CategoryDao categories = new CategoryDao();

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        request.setAttribute("categories", categories.all(Web.user(request).id()));
        Web.show(request, response, "settings");
    }

    @Override
    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        User user = Web.user(request);
        switch (String.valueOf(request.getParameter("action"))) {
            case "profile" -> {
                users.saveProfile(user.id(), Web.text(request, "name", "Name"),
                        Web.moneyOrZero(request, "income", "Income"), Web.moneyOrZero(request, "budget", "Budget"));
                Web.message(request, "Profile saved.");
            }
            case "addCategory" -> {
                categories.add(user.id(), Web.text(request, "name", "Name"), Web.moneyOrZero(request, "limit", "Limit"), color(request));
                Web.message(request, "Category added.");
            }
            case "saveCategory" -> {
                categories.save(user.id(), Web.id(request, "id"), Web.text(request, "name", "Name"),
                        Web.moneyOrZero(request, "limit", "Limit"), color(request));
                Web.message(request, "Category saved.");
            }
            case "deleteCategory" -> {
                categories.delete(user.id(), Web.id(request, "id"));
                Web.message(request, "Category deleted.");
            }
            case "password" -> {
                String current = request.getParameter("current");
                if (current == null || current.length() > 100 || !Passwords.matches(current, user.passwordHash())) {
                    throw new IllegalArgumentException("Your current password is wrong.");
                }
                users.savePassword(user.id(), Web.newPassword(request));
                Web.message(request, "Password changed.");
            }
            default -> throw new IllegalArgumentException("Unknown action.");
        }
        return "/settings";
    }

    private static String color(HttpServletRequest request) {
        String color = Web.text(request, "color", "Colour");
        if (!color.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("Colour is not valid.");
        }
        return color;
    }
}
