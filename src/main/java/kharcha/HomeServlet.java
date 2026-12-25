package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;

/** The dashboard and the advisor page. Both show this month's numbers. */
@WebServlet({"/home", "/advisor"})
public class HomeServlet extends PageServlet {
    private final ExpenseDao expenses = new ExpenseDao();

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int userId = Web.user(request).id();
        LocalDate today = Web.today();
        YearMonth month = YearMonth.from(today);
        request.setAttribute("spent", expenses.spentIn(userId, month));
        request.setAttribute("spentToday", expenses.spentOn(userId, today));
        request.setAttribute("byCategory", expenses.byCategory(userId, month));
        if (request.getServletPath().equals("/home")) {
            request.setAttribute("goals", new GoalDao().all(userId));
            request.setAttribute("investments", new InvestmentDao().all(userId));
            Web.show(request, response, "home");
        } else {
            request.setAttribute("months", expenses.lastSixMonths(userId, month));
            Web.show(request, response, "advisor");
        }
    }
}
