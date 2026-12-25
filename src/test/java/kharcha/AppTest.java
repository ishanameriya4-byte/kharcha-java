package kharcha;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Runs the real app on a free port with an empty database and a fixed clock. */
class AppTest {
    private static final LocalDate TODAY = LocalDate.of(2027, 1, 10);
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    private Tomcat tomcat;
    private Path database;
    private String base;

    /** A separate browser session. */
    private class Browser {
        private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager())
                .followRedirects(HttpClient.Redirect.NORMAL).build();

        HttpResponse<String> get(String path) throws Exception {
            return client.send(HttpRequest.newBuilder(URI.create(base + path)).build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> post(String path, String... fields) throws Exception {
            Matcher token = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"").matcher(get("/expense").body());
            StringBuilder body = new StringBuilder("csrf=" + (token.find() ? token.group(1) : ""));
            for (int i = 0; i < fields.length; i += 2) {
                body.append('&').append(fields[i]).append('=').append(URLEncoder.encode(fields[i + 1], StandardCharsets.UTF_8));
            }
            return send(path, body.toString());
        }

        HttpResponse<String> send(String path, String body) throws Exception {
            return client.send(HttpRequest.newBuilder(URI.create(base + path))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
        }
    }

    @BeforeEach
    void start() throws Exception {
        database = Files.createTempFile("kharcha", ".db");
        Database.useFile(database.toString());
        setTime(LocalTime.of(18, 30));
        tomcat = Main.start(0);
        base = "http://127.0.0.1:" + tomcat.getConnector().getLocalPort();
    }

    @AfterEach
    void stop() throws Exception {
        tomcat.stop();
        tomcat.destroy();
        Files.deleteIfExists(database);
    }

    private static void setTime(LocalTime time) {
        Web.clock = Clock.fixed(TODAY.atTime(time).atZone(INDIA).toInstant(), INDIA);
    }

    private Browser signUp(String name) throws Exception {
        Browser browser = new Browser();
        browser.get("/login");
        Matcher token = Pattern.compile("name=\"csrf\" value=\"([^\"]+)\"").matcher(browser.get("/signup").body());
        assertTrue(token.find());
        HttpResponse<String> page = browser.send("/signup", "csrf=" + token.group(1) + "&name=" + name + "&email=" + name
                + "@example.com&password=password123");
        assertTrue(page.body().contains("Welcome!"));
        return browser;
    }

    private HttpResponse<String> spend(Browser browser, String amount, String category, String time, String note) throws Exception {
        return browser.post("/expense", "amount", amount, "category", categoryId(browser, category), "time", time,
                "paidBy", "UPI", "note", note);
    }

    private static String categoryId(Browser browser, String name) throws Exception {
        Matcher id = Pattern.compile("name=\"category\" value=\"(\\d+)\"[^>]*><span><i[^>]*></i>" + name + "<")
                .matcher(browser.get("/expense").body());
        return id.find() ? id.group(1) : "0";
    }

    private static String find(String pattern, String text) {
        Matcher matcher = Pattern.compile(pattern).matcher(text);
        assertTrue(matcher.find(), pattern + " not found");
        return matcher.group(1);
    }

    @Test
    void pagesNeedALogin() throws Exception {
        for (String page : new String[] {"/", "/home", "/expenses", "/expense", "/goals", "/advisor", "/investments", "/settings"}) {
            assertTrue(new Browser().get(page).body().contains("Log in"), page);
        }
    }

    @Test
    void everyPageOpensForANewUser() throws Exception {
        Browser asha = signUp("asha");
        for (String page : new String[] {"/home", "/expenses", "/expense", "/goals", "/advisor", "/investments", "/settings"}) {
            HttpResponse<String> response = asha.get(page);
            assertEquals(200, response.statusCode(), page);
            assertTrue(response.body().contains("🏠") && !response.body().contains("Â"), page + " has broken characters");
        }
        assertEquals(404, asha.get("/nothing").statusCode());
    }

    @Test
    void wrongPasswordsAreRefusedAndThenBlocked() throws Exception {
        signUp("asha");
        Browser stranger = new Browser();
        for (int i = 0; i < 8; i++) {
            assertTrue(stranger.post("/login", "email", "asha@example.com", "password", "wrong-one").body().contains("Wrong email or password"));
        }
        assertTrue(stranger.post("/login", "email", "asha@example.com", "password", "password123").body().contains("Too many wrong attempts"));
        assertTrue(stranger.post("/login", "email", "nobody@example.com", "password", "x").body().contains("Wrong email or password"));
    }

    @Test
    void anExpenseCanBeAddedEditedAndDeleted() throws Exception {
        Browser asha = signUp("asha");
        spend(asha, "99.50", "Food", "2027-01-10T12:00", "Lunch");
        String list = asha.get("/expenses").body();
        assertTrue(list.contains("Lunch") && list.contains("₹99.50"));
        String id = find("/expense\\?id=(\\d+)", list);
        asha.post("/expense", "id", id, "amount", "120", "category", categoryId(asha, "Travel"), "time", "2027-01-09T08:00",
                "paidBy", "Cash", "note", "Bus");
        list = asha.get("/expenses").body();
        assertTrue(list.contains("Bus") && list.contains("₹120") && list.contains("Cash") && !list.contains("Lunch"));
        asha.post("/expenses", "id", id);
        assertTrue(asha.get("/expenses").body().contains("0 expenses"));
    }

    @Test
    void badExpensesAreRefused() throws Exception {
        Browser asha = signUp("asha");
        for (String amount : new String[] {"0", "-5", "abc", "1.234", "", "1e9", "99999999999"}) {
            spend(asha, amount, "Food", "2027-01-10T12:00", "bad");
        }
        spend(asha, "5", "Food", "nonsense", "bad");
        spend(asha, "5", "Food", "2027-02-30T10:00", "bad");
        spend(asha, "5", "No such category", "2027-01-10T12:00", "bad");
        spend(asha, "5", "Food", "2027-01-10T12:00", "x".repeat(101));
        assertTrue(asha.get("/expenses?month=").body().contains("0 expenses"));
    }

    @Test
    void oneUserCannotReachAnothersRecords() throws Exception {
        Browser asha = signUp("asha");
        Browser ravi = signUp("ravi");
        spend(asha, "50", "Food", "2027-01-10T12:00", "Private lunch");
        asha.post("/goals", "action", "add", "title", "Bike", "target", "1000", "deadline", "2027-06-01");
        asha.post("/investments", "action", "add", "type", "Gold", "name", "Coin", "paid", "500");
        String expense = find("/expense\\?id=(\\d+)", asha.get("/expenses").body());
        String food = categoryId(asha, "Food");

        assertEquals(404, ravi.get("/expense?id=" + expense).statusCode());
        ravi.post("/expenses", "id", expense);
        ravi.post("/expense", "id", expense, "amount", "1", "category", categoryId(ravi, "Food"), "time", "2027-01-10T12:00", "paidBy", "UPI");
        ravi.post("/expense", "amount", "1", "category", food, "time", "2027-01-10T12:00", "paidBy", "UPI");
        ravi.post("/goals", "action", "money", "id", "1", "amount", "5");
        ravi.post("/goals", "action", "delete", "id", "1");
        ravi.post("/investments", "action", "value", "id", "1", "value", "1");
        ravi.post("/investments", "action", "delete", "id", "1");
        ravi.post("/settings", "action", "saveCategory", "id", food, "name", "Hacked", "limit", "0", "color", "#000000");
        ravi.post("/settings", "action", "deleteCategory", "id", food);

        assertTrue(ravi.get("/expenses?month=").body().contains("0 expenses"));
        assertTrue(asha.get("/expenses").body().contains("₹50"));
        assertTrue(asha.get("/goals").body().contains("<b>₹0</b> of ₹1,000"));
        assertTrue(asha.get("/investments").body().contains("₹500"));
        assertFalse(asha.get("/settings").body().contains("Hacked"));
    }

    @Test
    void theDashboardAddsUpTheRightDays() throws Exception {
        Browser asha = signUp("asha");
        asha.post("/settings", "action", "profile", "name", "Asha", "income", "50000", "budget", "10000");
        spend(asha, "0.10", "Food", "2027-01-10T00:01", "");
        spend(asha, "0.20", "Food", "2027-01-10T23:59", "");
        spend(asha, "700", "Travel", "2027-01-01T00:00", "");
        spend(asha, "5000", "Bills", "2026-12-31T23:59", "");
        String home = asha.get("/home").body();
        assertTrue(home.contains("₹700.30 spent"));
        assertTrue(home.contains("<p class=\"number\">₹0.30</p>"));
        assertTrue(home.contains("₹9,299.70"));
        assertTrue(asha.get("/advisor").body().contains("₹5,000"));
    }

    @Test
    void categoryLimitsWarnAndRenamingKeepsExpenses() throws Exception {
        Browser asha = signUp("asha");
        String food = categoryId(asha, "Food");
        spend(asha, "85", "Food", "2027-01-10T12:00", "");
        asha.post("/settings", "action", "saveCategory", "id", food, "name", "Groceries", "limit", "100", "color", "#112233");
        assertTrue(asha.get("/home").body().contains("₹85 of your ₹100 limit used"));
        assertTrue(asha.get("/expenses").body().contains("Groceries"));
        assertTrue(asha.post("/settings", "action", "addCategory", "name", "groceries", "limit", "", "color", "#112233").body().contains("already have"));
        assertTrue(asha.post("/settings", "action", "deleteCategory", "id", food).body().contains("has 1 expense"));
    }

    @Test
    void filtersAndCsvWork() throws Exception {
        Browser asha = signUp("asha");
        spend(asha, "10", "Food", "2027-01-05T12:00", "=1+1, \"tea\"");
        spend(asha, "20", "Travel", "2026-12-05T12:00", "Bus 100%");
        assertTrue(asha.get("/expenses").body().contains("1 expense, ₹10"));
        assertTrue(asha.get("/expenses?month=").body().contains("2 expenses, ₹30"));
        assertTrue(asha.get("/expenses?month=&words=TEA").body().contains("1 expense, ₹10"));
        assertTrue(asha.get("/expenses?month=&words=%25").body().contains("1 expense, ₹20"));
        assertTrue(asha.get("/expenses?month=&words=x'%20OR%201=1").body().contains("0 expenses"));
        String csv = asha.get("/expenses?month=&format=csv").body();
        assertTrue(csv.contains("2027-01-05,12:00,\"Food\",10,UPI,\"'=1+1, \"\"tea\"\"\""), csv);
    }

    @Test
    void goalsAndInvestmentsAreUpdated() throws Exception {
        Browser asha = signUp("asha");
        asha.post("/goals", "action", "add", "title", "Laptop", "target", "60000", "saved", "15000", "deadline", "2027-07-10");
        assertTrue(asha.post("/goals", "action", "money", "id", "1", "amount", "5000").body().contains("33%"));
        assertTrue(asha.post("/goals", "action", "add", "title", "Old", "target", "5", "deadline", "2027-01-01").body().contains("already passed"));
        asha.post("/investments", "action", "add", "type", "Mutual fund", "name", "Index", "paid", "10000");
        assertTrue(asha.post("/investments", "action", "value", "id", "1", "value", "10640").body().contains("+6.40%"));
    }

    @Test
    void userTextIsShownAsTextNotAsHtml() throws Exception {
        Browser asha = signUp("asha");
        spend(asha, "10", "Food", "2027-01-10T12:00", "<script>alert(1)</script>");
        String list = asha.get("/expenses").body();
        assertTrue(list.contains("&lt;script&gt;alert(1)") && !list.contains("<script>alert(1)"));
    }

    @Test
    void formsWithoutTheTokenAreRefused() throws Exception {
        assertEquals(403, signUp("asha").send("/expenses", "id=1").statusCode());
    }

    @Test
    void passwordChangeAndLogout() throws Exception {
        Browser asha = signUp("asha");
        assertTrue(asha.post("/settings", "action", "password", "current", "wrong", "password", "new-password").body().contains("current password is wrong"));
        assertTrue(asha.post("/settings", "action", "password", "current", "password123", "password", "new-password").body().contains("Password changed"));
        asha.post("/logout");
        assertTrue(asha.get("/home").body().contains("Log in"));
        assertTrue(asha.post("/login", "email", "asha@example.com", "password", "new-password").body().contains("Left this month")
                || asha.get("/home").body().contains("Spent this month"));
    }
}
