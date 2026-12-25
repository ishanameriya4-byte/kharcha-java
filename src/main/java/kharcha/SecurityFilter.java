package kharcha;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

/** Runs before every page: checks the form token and the login. */
@WebFilter("/*")
public class SecurityFilter extends HttpFilter {
    private final UserDao users = new UserDao();

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        String path = request.getServletPath();
        if (path.startsWith("/static/")) {
            chain.doFilter(request, response);
            return;
        }
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store"); // the Back button shows nothing after logging out
        HttpSession session = request.getSession();
        if (session.getAttribute("csrf") == null) {
            session.setAttribute("csrf", UUID.randomUUID().toString());
        }
        // The token proves that the form came from our own page
        if (request.getMethod().equals("POST") && !session.getAttribute("csrf").equals(request.getParameter("csrf"))) {
            response.sendError(403, "This form has expired. Go back and refresh the page.");
            return;
        }
        try {
            Integer userId = (Integer) session.getAttribute("userId");
            User user = userId == null ? null : users.findById(userId);
            boolean openPage = path.equals("/login") || path.equals("/signup");
            if (user == null && !openPage) {
                response.sendRedirect("/login");
            } else if (user != null && (openPage || path.equals("/") || path.isEmpty())) {
                response.sendRedirect("/home");
            } else {
                request.setAttribute("user", user);
                chain.doFilter(request, response);
            }
        } catch (SQLException error) {
            throw new ServletException(error);
        }
    }
}
