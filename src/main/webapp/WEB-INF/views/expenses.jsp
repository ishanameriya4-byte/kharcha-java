<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%
  String month = (String) request.getAttribute("month");
  String words = (String) request.getAttribute("words");
  int chosen = (Integer) request.getAttribute("category");
  List<Expense> expenses = (List<Expense>) request.getAttribute("expenses");
  Set<String> months = new TreeSet<>(Comparator.reverseOrder());
  months.addAll((List<String>) request.getAttribute("months"));
  months.add(YearMonth.from(today).toString());
  if (!month.isEmpty()) months.add(month);
  DateTimeFormatter TIME = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", Locale.ENGLISH);
  long total = 0;
  for (Expense e : expenses) total += e.amount();
%>
<h1>Expenses</h1>
<form class="filters">
  <label>Month <select name="month">
    <option value="">All months</option>
    <% for (String m : months) { %>
    <option value="<%= m %>" <%= m.equals(month) ? "selected" : "" %>><%= YearMonth.parse(m).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)) %></option>
    <% } %>
  </select></label>
  <label>Category <select name="category">
    <option value="0">All</option>
    <% for (Category c : (List<Category>) request.getAttribute("categories")) { %>
    <option value="<%= c.id() %>" <%= c.id() == chosen ? "selected" : "" %>><%= Web.escape(c.name()) %></option>
    <% } %>
  </select></label>
  <label>Search notes <input type="search" name="words" maxlength="100" value="<%= Web.escape(words) %>"></label>
  <button class="second">Show</button>
  <button class="second" name="format" value="csv">CSV</button>
</form>
<p class="small"><%= expenses.size() %> <%= expenses.size() == 1 ? "expense" : "expenses" %>, <%= Web.rupees(total) %> in total</p>
<% if (expenses.isEmpty()) { %><p class="card small center">Nothing here. Press + to add an expense.</p><% } %>
<% for (Expense e : expenses) { %>
<div class="card row">
  <div>
    <b><%= Web.escape(e.note().isEmpty() ? e.category() : e.note()) %></b>
    <p class="small"><%= Web.escape(e.category()) %> · <%= e.paidBy() %> · <%= e.time().format(TIME) %></p>
  </div>
  <div class="actions">
    <b class="number"><%= Web.rupees(e.amount()) %></b>
    <a class="icon" href="/expense?id=<%= e.id() %>" aria-label="Edit">✏️</a>
    <form method="post" data-confirm="Delete this expense?"><%= csrf %><input type="hidden" name="id" value="<%= e.id() %>"><button class="icon" aria-label="Delete">🗑️</button></form>
  </div>
</div>
<% } %>
<%@ include file="footer.jspf" %>
