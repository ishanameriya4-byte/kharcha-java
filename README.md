# Kharcha (Java)

A personal finance web app in Java: record spending, keep to a monthly budget, save towards goals and track investments.

![Dashboard](docs/dashboard.png)

*Sample data.*

## Features

- **Expenses:** add, edit, delete, filter by month or category, search notes, download as CSV
- **Budget:** a monthly budget and a limit for each category, with a warning from 80% of a limit
- **Safe to spend today:** the budget left, shared over the days left in the month
- **Goals:** how much to save each month for each goal
- **Investments:** what you paid and what they are worth; you enter the values yourself
- **Advisor:** savings rate, month-end forecast and a six-month chart, from simple calculations (no AI)

## Tech stack

Java 17, Servlets, JSP, JDBC, SQLite, HTML, CSS, a little JavaScript, Apache Tomcat, JUnit, Maven

## Run it

You need JDK 17 or newer and Maven.

```bash
mvn compile exec:java
```

Open http://localhost:8081 and sign up. In NetBeans, open the folder and press Run. The data is saved in `kharcha.db`.

## Tests

```bash
mvn test
```

19 tests cover the calculations, login, input checks, access between users, filters and CSV.

## How a request works

1. `SecurityFilter` checks the login and the form token.
2. The servlet for that address reads the form and calls a DAO.
3. The DAO runs SQL through `Database`, which holds all the JDBC code.
4. The servlet passes the result to a JSP page, which makes the HTML.

| Files | Job |
|---|---|
| `Main` | Starts Tomcat |
| `SecurityFilter`, `Passwords` | Login checks, password hashing |
| `...Servlet` | One for each page; `PageServlet` holds what they share |
| `...Dao` | One for each table |
| `BudgetRules` | The calculations |
| `User`, `Expense`, `Goal` and others | One row of a table |
| `Web` | Reading forms, showing money |
| `WEB-INF/views/*.jsp` | The pages |

Money is stored in paise as whole numbers, because decimals such as 0.1 are not exact in a computer.
