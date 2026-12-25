<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%
  Expense expense = (Expense) request.getAttribute("expense"); // null when adding
  List<Category> categories = (List<Category>) request.getAttribute("categories");
  int chosen = expense != null ? expense.categoryId() : categories.isEmpty() ? 0 : categories.get(0).id();
  String paidBy = expense != null ? expense.paidBy() : "UPI";
  LocalDateTime time = expense != null ? expense.time() : Web.now();
%>
<form class="card narrow" method="post" action="/expense">
  <h1><%= expense == null ? "Add expense" : "Edit expense" %></h1>
  <%= csrf %>
  <% if (expense != null) { %><input type="hidden" name="id" value="<%= expense.id() %>"><% } %>
  <label>Amount (₹) <input class="number" name="amount" inputmode="decimal" pattern="\d{1,9}(\.\d{1,2})?" title="An amount such as 250 or 99.50" required autofocus
      value="<%= expense == null ? "" : Web.plain(expense.amount()) %>"></label>
  <fieldset><legend>Category</legend>
    <% if (categories.isEmpty()) { %><a href="/settings">Add a category first</a><% } %>
    <% for (Category c : categories) { %>
    <label class="chip"><input type="radio" name="category" value="<%= c.id() %>" <%= c.id() == chosen ? "checked" : "" %>><span><i class="dot" style="background:<%= c.color() %>"></i><%= Web.escape(c.name()) %></span></label>
    <% } %>
  </fieldset>
  <fieldset><legend>Paid by</legend>
    <% for (String way : ExpenseServlet.PAID_BY) { %>
    <label class="chip"><input type="radio" name="paidBy" value="<%= way %>" <%= way.equals(paidBy) ? "checked" : "" %>><span><%= way %></span></label>
    <% } %>
  </fieldset>
  <label>Date and time <input type="datetime-local" name="time" required value="<%= time.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")) %>"></label>
  <label>Note (optional) <input name="note" maxlength="100" placeholder="What was this for?" value="<%= expense == null ? "" : Web.escape(expense.note()) %>"></label>
  <button>Save expense</button>
  <a class="small center" href="/expenses">Cancel</a>
</form>
<%@ include file="footer.jspf" %>
