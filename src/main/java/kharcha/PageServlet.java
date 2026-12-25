package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * What all pages have in common. load() collects the data for the JSP. save() handles a submitted form and returns
 * the page to open next. If save() refuses the form, its message is shown on the same page.
 */
public abstract class PageServlet extends HttpServlet {
    protected abstract void load(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException;

    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException, IOException {
        response.sendError(405);
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            load(request, response);
        } catch (SQLException error) {
            throw new ServletException(error);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String next;
        try {
            next = save(request, response);
        } catch (IllegalArgumentException error) {
            Web.message(request, error.getMessage());
            next = request.getServletPath() + (Web.id(request, "id") > 0 && request.getServletPath().equals("/expense")
                    ? "?id=" + Web.id(request, "id") : "");
        } catch (SQLException error) {
            throw new ServletException(error);
        }
        if (next != null) {
            response.sendRedirect(next); // so that refreshing the page doesn't send the form again
        }
    }
}
