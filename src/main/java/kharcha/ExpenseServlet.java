package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/** The form to add an expense, or to edit one when the address has ?id= */
@WebServlet("/expense")
public class ExpenseServlet extends PageServlet {
    public static final List<String> PAID_BY = List.of("UPI", "Cash", "Card");

    private final ExpenseDao expenses = new ExpenseDao();

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int userId = Web.user(request).id();
        if (request.getParameter("id") != null) {
            Expense expense = expenses.findById(userId, Web.id(request, "id"));
            if (expense == null) {
                response.sendError(404);
                return;
            }
            request.setAttribute("expense", expense);
        }
        request.setAttribute("categories", new CategoryDao().all(userId));
        Web.show(request, response, "expense");
    }

    @Override
    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        int userId = Web.user(request).id();
        int id = Web.id(request, "id");
        int category = Web.id(request, "category");
        long amount = Web.money(request, "amount", "Amount");
        LocalDateTime time = Web.dateTime(request, "time", "Date");
        String note = Web.optionalText(request, "note", "Note");
        String paidBy = Web.oneOf(request, "paidBy", "Payment type", PAID_BY);
        if (id == 0) {
            expenses.add(userId, category, amount, time, note, paidBy);
        } else {
            expenses.save(userId, id, category, amount, time, note, paidBy);
        }
        Web.message(request, "Expense saved.");
        return id == 0 ? "/home" : "/expenses?month=" + time.toString().substring(0, 7);
    }
}
