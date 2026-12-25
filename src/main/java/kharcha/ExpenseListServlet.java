package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.List;

/** The list of expenses, with filters, delete and CSV download. */
@WebServlet("/expenses")
public class ExpenseListServlet extends PageServlet {
    private final ExpenseDao expenses = new ExpenseDao();

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        int userId = Web.user(request).id();
        String month = request.getParameter("month"); // empty means all months
        if (month == null || !month.matches("|\\d{4}-\\d{2}")) {
            month = YearMonth.from(Web.today()).toString();
        }
        String words = request.getParameter("words") == null ? "" : request.getParameter("words").trim();
        int category = Web.id(request, "category");
        List<Expense> found = expenses.search(userId, month, category, words);
        if ("csv".equals(request.getParameter("format"))) {
            sendCsv(response, found);
            return;
        }
        request.setAttribute("month", month);
        request.setAttribute("words", words);
        request.setAttribute("category", category);
        request.setAttribute("months", expenses.months(userId));
        request.setAttribute("categories", new CategoryDao().all(userId));
        request.setAttribute("expenses", found);
        Web.show(request, response, "expenses");
    }

    @Override
    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        expenses.delete(Web.user(request).id(), Web.id(request, "id"));
        Web.message(request, "Expense deleted.");
        return "/expenses";
    }

    private void sendCsv(HttpServletResponse response, List<Expense> found) throws IOException {
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"kharcha.csv\"");
        PrintWriter out = response.getWriter();
        out.print("\uFEFFDate,Time,Category,Amount,Paid by,Note\r\n"); // the first mark tells Excel this is UTF-8
        for (Expense e : found) {
            out.print(e.time().toLocalDate() + "," + e.time().toLocalTime() + "," + csv(e.category()) + ","
                    + Web.plain(e.amount()) + "," + e.paidBy() + "," + csv(e.note()) + "\r\n");
        }
    }

    /** Quotes the text. A leading ' stops Excel from running text such as =1+1 as a formula. */
    private static String csv(String text) {
        String safe = text.matches("(?s)[=+\\-@\\t].*") ? "'" + text : text;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
