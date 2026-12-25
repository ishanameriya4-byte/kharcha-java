package kharcha;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;

/** Small helpers shared by the servlets and JSP pages. */
public class Web {
    /** Indian time wherever the server runs. Tests replace this with a fixed clock. */
    public static Clock clock = Clock.system(ZoneId.of("Asia/Kolkata"));

    public static LocalDateTime now() {
        return LocalDateTime.now(clock);
    }

    public static LocalDate today() {
        return now().toLocalDate();
    }

    public static User user(HttpServletRequest request) {
        return (User) request.getAttribute("user"); // put there by SecurityFilter
    }

    public static void show(HttpServletRequest request, HttpServletResponse response, String page)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(request, response);
    }

    /** Saves a message that the next page shows once. */
    public static void message(HttpServletRequest request, String text) {
        request.getSession().setAttribute("message", text);
    }

    /** Stops if an UPDATE or DELETE matched no row: the record is gone, or it belongs to another user. */
    public static void mustChange(int rows) {
        if (rows == 0) {
            throw new IllegalArgumentException("That record was not found.");
        }
    }

    // ---------- Reading and checking form fields ----------

    public static String optionalText(HttpServletRequest request, String field, String label) {
        String value = request.getParameter(field);
        value = value == null ? "" : value.trim();
        if (value.length() > 100) {
            throw new IllegalArgumentException(label + " can have at most 100 characters.");
        }
        return value;
    }

    public static String text(HttpServletRequest request, String field, String label) {
        String value = optionalText(request, field, label);
        if (value.isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        return value;
    }

    public static String email(HttpServletRequest request) {
        String value = text(request, "email", "Email").toLowerCase();
        if (!value.matches("[^@\\s]+@[^@\\s]+")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        return value;
    }

    public static String newPassword(HttpServletRequest request) {
        String value = request.getParameter("password");
        if (value == null || value.length() < 8 || value.length() > 100) {
            throw new IllegalArgumentException("The password must have 8 to 100 characters.");
        }
        return value;
    }

    /** Reads rupees such as 120 or 99.50 and returns paise. An empty field counts as 0. */
    public static long moneyOrZero(HttpServletRequest request, String field, String label) {
        String value = optionalText(request, field, label);
        if (value.isEmpty()) {
            return 0;
        }
        if (!value.matches("\\d{1,9}(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException(label + " must be an amount such as 250 or 99.50.");
        }
        return new BigDecimal(value).movePointRight(2).longValueExact();
    }

    public static long money(HttpServletRequest request, String field, String label) {
        long paise = moneyOrZero(request, field, label);
        if (paise == 0) {
            throw new IllegalArgumentException(label + " must be more than zero.");
        }
        return paise;
    }

    /** 0 if the field is missing or is not a number, which matches no record. */
    public static int id(HttpServletRequest request, String field) {
        try {
            return Integer.parseInt(request.getParameter(field));
        } catch (NumberFormatException error) {
            return 0;
        }
    }

    public static String oneOf(HttpServletRequest request, String field, String label, java.util.List<String> options) {
        String value = request.getParameter(field);
        if (value == null || !options.contains(value)) {
            throw new IllegalArgumentException(label + " is not valid.");
        }
        return value;
    }

    public static LocalDate date(HttpServletRequest request, String field, String label) {
        try {
            return checkYear(LocalDate.parse(text(request, field, label)));
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("Enter a valid date.");
        }
    }

    public static LocalDateTime dateTime(HttpServletRequest request, String field, String label) {
        try {
            LocalDateTime time = LocalDateTime.parse(text(request, field, label)).withSecond(0).withNano(0);
            checkYear(time.toLocalDate());
            return time;
        } catch (DateTimeParseException error) {
            throw new IllegalArgumentException("Enter a valid date and time.");
        }
    }

    private static LocalDate checkYear(LocalDate date) {
        if (date.getYear() < 2000 || date.getYear() > 2100) {
            throw new IllegalArgumentException("The year must be between 2000 and 2100.");
        }
        return date;
    }

    // ---------- Showing values ----------

    /** Paise to rupees with Indian commas: 12345650 becomes ₹1,23,456.50. */
    public static String rupees(long paise) {
        String digits = Long.toString(Math.abs(paise) / 100);
        StringBuilder text = new StringBuilder(digits);
        for (int i = digits.length() - 3; i > 0; i -= 2) {
            text.insert(i, ',');
        }
        long rest = Math.abs(paise) % 100;
        return (paise < 0 ? "-₹" : "₹") + text + (rest == 0 ? "" : String.format(".%02d", rest));
    }

    /** Paise to the plain number a form field needs: 9950 becomes 99.50. */
    public static String plain(long paise) {
        return BigDecimal.valueOf(paise, 2).stripTrailingZeros().toPlainString();
    }

    /** Green, yellow from 75% and red from 100%. */
    public static String level(double percent) {
        return percent >= 100 ? "red" : percent >= 75 ? "yellow" : "green";
    }

    /** Makes user text safe to show inside HTML. */
    public static String escape(Object value) {
        return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
