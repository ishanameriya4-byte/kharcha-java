package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

/** Savings goals. */
@WebServlet("/goals")
public class GoalServlet extends PageServlet {
    private final GoalDao goals = new GoalDao();

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        request.setAttribute("goals", goals.all(Web.user(request).id()));
        Web.show(request, response, "goals");
    }

    @Override
    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        int userId = Web.user(request).id();
        switch (String.valueOf(request.getParameter("action"))) {
            case "add" -> {
                LocalDate deadline = Web.date(request, "deadline", "Deadline");
                if (deadline.isBefore(Web.today())) {
                    throw new IllegalArgumentException("The deadline has already passed.");
                }
                goals.add(userId, Web.text(request, "title", "Title"), Web.money(request, "target", "Target"),
                        Web.moneyOrZero(request, "saved", "Already saved"), deadline);
                Web.message(request, "Goal added.");
            }
            case "money" -> {
                goals.addMoney(userId, Web.id(request, "id"), Web.money(request, "amount", "Amount"));
                Web.message(request, "Money added to your goal.");
            }
            case "delete" -> {
                goals.delete(userId, Web.id(request, "id"));
                Web.message(request, "Goal deleted.");
            }
            default -> throw new IllegalArgumentException("Unknown action.");
        }
        return "/goals";
    }
}
