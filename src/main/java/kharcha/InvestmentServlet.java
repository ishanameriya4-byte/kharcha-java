package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Investments and what they are worth now. */
@WebServlet("/investments")
public class InvestmentServlet extends PageServlet {
    public static final List<String> TYPES = List.of("Mutual fund", "Share", "Gold", "Fixed deposit");

    private final InvestmentDao investments = new InvestmentDao();

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        request.setAttribute("investments", investments.all(Web.user(request).id()));
        Web.show(request, response, "investments");
    }

    @Override
    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        int userId = Web.user(request).id();
        switch (String.valueOf(request.getParameter("action"))) {
            case "add" -> {
                investments.add(userId, Web.oneOf(request, "type", "Type", TYPES), Web.text(request, "name", "Name"),
                        Web.money(request, "paid", "Amount paid"), Web.today());
                Web.message(request, "Investment added.");
            }
            case "value" -> {
                Web.text(request, "value", "Value"); // 0 is allowed, but not an empty field
                investments.saveValue(userId, Web.id(request, "id"), Web.moneyOrZero(request, "value", "Value"), Web.today());
                Web.message(request, "Value updated.");
            }
            case "delete" -> {
                investments.delete(userId, Web.id(request, "id"));
                Web.message(request, "Investment deleted.");
            }
            default -> throw new IllegalArgumentException("Unknown action.");
        }
        return "/investments";
    }
}
