<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%
  List<Investment> investments = (List<Investment>) request.getAttribute("investments");
  long paid = 0, value = 0;
  for (Investment i : investments) { paid += i.paid(); value += i.value(); }
%>
<h1>Investments</h1>
<section class="card">
  <h2>Current value</h2>
  <p class="big"><%= Web.rupees(value) %></p>
  <p>Paid <%= Web.rupees(paid) %><% if (paid > 0) { %> · <b class="<%= value < paid ? "loss" : "gain" %>"><%= Web.rupees(value - paid) %> (<%= String.format("%+.2f%%", BudgetRules.percent(value - paid, paid)) %>)</b><% } %></p>
</section>
<% if (investments.isEmpty()) { %><p class="card small center">Nothing recorded yet.</p><% } %>
<% for (Investment i : investments) { long change = i.value() - i.paid(); %>
<section class="card">
  <div class="row"><div><b><%= Web.escape(i.name()) %></b><p class="small"><%= i.type() %> · value from <%= i.valueDate().format(DAY) %></p></div>
    <div class="actions"><div><b class="number"><%= Web.rupees(i.value()) %></b>
      <p class="small <%= change < 0 ? "loss" : change > 0 ? "gain" : "" %>"><%= Web.rupees(change) %> (<%= String.format("%+.2f%%", BudgetRules.percent(change, i.paid())) %>)</p></div>
    <form method="post" data-confirm="Delete this record?"><%= csrf %><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="<%= i.id() %>"><button class="icon" aria-label="Delete">🗑️</button></form></div></div>
  <form class="filters" method="post"><%= csrf %><input type="hidden" name="action" value="value"><input type="hidden" name="id" value="<%= i.id() %>">
    <input name="value" aria-label="Worth now" inputmode="decimal" value="<%= Web.plain(i.value()) %>" required><button class="second">Update value</button></form>
</section>
<% } %>
<form class="card" method="post">
  <h2>Record an investment</h2>
  <%= csrf %><input type="hidden" name="action" value="add">
  <div class="columns">
    <label>Type <select name="type"><% for (String type : InvestmentServlet.TYPES) { %><option><%= type %></option><% } %></select></label>
    <label>Name <input name="name" maxlength="100" placeholder="e.g. Nifty 50 fund" required></label>
    <label>Amount paid (₹) <input name="paid" inputmode="decimal" required></label>
  </div>
  <button>Add investment</button>
  <p class="small">You enter the values yourself. Kharcha doesn't fetch market prices.</p>
</form>
<%@ include file="footer.jspf" %>
