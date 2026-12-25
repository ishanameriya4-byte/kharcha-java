<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<% List<Goal> goals = (List<Goal>) request.getAttribute("goals"); %>
<h1>Goals</h1>
<%
  long needed = 0;
  for (Goal g : goals) if (!g.deadline().isBefore(today)) needed += BudgetRules.monthlySaving(g, today);
  long free = user.income() - user.budget();
  if (needed > 0 && user.income() > 0 && user.budget() > 0) {
%>
<p class="notice <%= needed > free ? "yellow" : "" %>">Your goals need <%= Web.rupees((needed + 99) / 100 * 100) %> a month.
  Income minus budget leaves <%= Web.rupees(free) %>, <%= needed > free ? "which is not enough for all of them." : "so they fit." %></p>
<% } %>
<% if (goals.isEmpty()) { %><p class="card small center">No goals yet. Add one and see how much to save each month.</p><% } %>
<% for (Goal g : goals) {
     double done = BudgetRules.percent(g.saved(), g.target());
     long days = ChronoUnit.DAYS.between(today, g.deadline()); %>
<section class="card">
  <div class="row"><div><b class="number"><%= Web.escape(g.title()) %></b><p class="small">By <%= g.deadline().format(DAY) %></p></div>
    <form method="post" data-confirm="Delete this goal?"><%= csrf %><input type="hidden" name="action" value="delete"><input type="hidden" name="id" value="<%= g.id() %>"><button class="icon" aria-label="Delete">🗑️</button></form></div>
  <div class="row"><span><b><%= Web.rupees(g.saved()) %></b> of <%= Web.rupees(g.target()) %></span><b><%= (int) done %>%</b></div>
  <progress class="green" max="100" value="<%= Math.min(100, done) %>"></progress>
  <p><%= g.left() == 0 ? "🎉 Goal reached!"
      : days < 0 ? "The deadline has passed with " + Web.rupees(g.left()) + " still to save."
      : days < 31 ? Web.rupees(g.left()) + " to save in " + (days == 0 ? "the last day." : days + (days == 1 ? " day." : " days."))
      : "Save " + Web.rupees((BudgetRules.monthlySaving(g, today) + 99) / 100 * 100) + " a month to get there." %></p>
  <% if (g.left() > 0) { %>
  <form class="filters" method="post"><%= csrf %><input type="hidden" name="action" value="money"><input type="hidden" name="id" value="<%= g.id() %>">
    <input name="amount" aria-label="Amount to add" placeholder="₹ amount" inputmode="decimal" required><button>Add money</button></form>
  <% } %>
</section>
<% } %>
<form class="card" method="post">
  <h2>New goal</h2>
  <%= csrf %><input type="hidden" name="action" value="add">
  <div class="columns">
    <label>Title <input name="title" maxlength="100" placeholder="e.g. Laptop" required></label>
    <label>Deadline <input type="date" name="deadline" min="<%= today %>" required></label>
    <label>Target (₹) <input name="target" inputmode="decimal" required></label>
    <label>Already saved (₹) <input name="saved" inputmode="decimal" placeholder="0"></label>
  </div>
  <button>Add goal</button>
</form>
<%@ include file="footer.jspf" %>
