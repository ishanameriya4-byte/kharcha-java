package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Sign up, log in and log out. */
@WebServlet({"/signup", "/login", "/logout"})
public class AccountServlet extends PageServlet {
    private static final int MAX_WRONG = 8;

    private final UserDao users = new UserDao();
    private final CategoryDao categories = new CategoryDao();
    private final Map<String, WrongLogins> wrongLogins = new ConcurrentHashMap<>();

    private record WrongLogins(int count, LocalDateTime until) {
    }

    @Override
    protected void load(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (request.getServletPath().equals("/logout")) {
            response.sendError(405); // logging out needs the form button
            return;
        }
        Web.show(request, response, request.getServletPath().substring(1));
    }

    @Override
    protected String save(HttpServletRequest request, HttpServletResponse response) throws SQLException {
        switch (request.getServletPath()) {
            case "/signup" -> {
                String name = Web.text(request, "name", "Name");
                String email = Web.email(request);
                String password = Web.newPassword(request);
                if (users.findByEmail(email) != null) {
                    throw new IllegalArgumentException("An account with this email already exists.");
                }
                users.add(name, email, password);
                User user = users.findByEmail(email);
                categories.addDefaults(user.id());
                startSession(request, user);
                Web.message(request, "Welcome! Set your monthly income and budget to get started.");
                return "/settings";
            }
            case "/login" -> {
                logIn(request);
                return "/home";
            }
            default -> {
                request.getSession().invalidate();
                return "/login";
            }
        }
    }

    private void logIn(HttpServletRequest request) throws SQLException {
        String email = Web.email(request);
        WrongLogins wrong = wrongLogins.get(email);
        if (wrong != null && wrong.until().isBefore(Web.now())) {
            wrongLogins.remove(email);
            wrong = null;
        }
        if (wrong != null && wrong.count() >= MAX_WRONG) {
            throw new IllegalArgumentException("Too many wrong attempts. Try again in 10 minutes.");
        }
        User user = users.findByEmail(email);
        String password = request.getParameter("password");
        if (user == null || password == null || password.length() > 100 || !Passwords.matches(password, user.passwordHash())) {
            wrongLogins.put(email, new WrongLogins(wrong == null ? 1 : wrong.count() + 1, Web.now().plusMinutes(10)));
            throw new IllegalArgumentException("Wrong email or password.");
        }
        wrongLogins.remove(email);
        startSession(request, user);
    }

    private void startSession(HttpServletRequest request, User user) {
        request.changeSessionId(); // a session ID known before login stops working
        request.getSession().setAttribute("userId", user.id());
    }
}
