<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%
  long spent = (Long) request.getAttribute("spent");
  long spentToday = (Long) request.getAttribute("spentToday");
  List<CategoryTotal> byCategory = (List<CategoryTotal>) request.getAttribute("byCategory");
  List<Goal> goals = (List<Goal>) request.getAttribute("goals");
  List<Investment> investments = (List<Investment>) request.getAttribute("investments");
  long budget = user.budget();
  double used = BudgetRules.percent(spent, budget);
  int hour = Web.now().getHour();
  int daysLeft = BudgetRules.daysLeft(today);
  long paid = 0, value = 0;
  for (Investment i : investments) { paid += i.paid(); value += i.value(); }
%>
<div class="row">
  <div>
    <h1>Good <%= hour < 12 ? "morning" : hour < 17 ? "afternoon" : "evening" %>, <%= Web.escape(user.name()) %></h1>
    <p class="small"><%= today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.ENGLISH)) %></p>
  </div>
  <a class="icon" href="/settings" aria-label="Settings">⚙️</a>
</div>

<% for (CategoryTotal c : byCategory) {
     if (c.limit() > 0 && c.spent() * 10 >= c.limit() * 8) { %>
<p class="notice <%= c.spent() > c.limit() ? "red" : "yellow" %>"><b><%= Web.escape(c.name()) %>:</b>
  <%= c.spent() > c.limit() ? Web.rupees(c.spent() - c.limit()) + " over your " + Web.rupees(c.limit()) + " limit"
      : Web.rupees(c.spent()) + " of your " + Web.rupees(c.limit()) + " limit used" %></p>
<% } } %>

<section class="card">
  <% if (budget > 0) { %>
  <h2><%= spent > budget ? "Over budget by" : "Left this month" %></h2>
  <p class="big <%= spent > budget ? "loss" : "" %>"><%= Web.rupees(Math.abs(budget - spent)) %></p>
  <div class="row small"><b><%= Web.rupees(spent) %> spent (<%= Math.round(used) %>%)</b><span>of <%= Web.rupees(budget) %></span></div>
  <progress class="<%= Web.level(used) %>" max="100" value="<%= Math.min(100, used) %>"></progress>
  <% } else { %>
  <h2>Spent this month</h2>
  <p class="big"><%= Web.rupees(spent) %></p>
  <p class="small"><a href="/settings">Set a monthly budget</a> to see what is left.</p>
  <% } %>
</section>

<div class="tiles">
  <section class="card"><h2>Spent today</h2><p class="number"><%= Web.rupees(spentToday) %></p>
    <p class="small"><%= daysLeft %> <%= daysLeft == 1 ? "day" : "days" %> left in the month</p></section>
  <section class="card"><h2>Safe to spend today</h2>
    <p class="number"><%= budget > 0 ? Web.rupees(BudgetRules.safeToday(budget, spent, spentToday, today) / 100 * 100) : "—" %></p>
    <p class="small"><%= budget > 0 ? "Budget left, shared over the days left" : "Needs a budget" %></p></section>
  <section class="card"><h2>Investments</h2><p class="number"><%= Web.rupees(value) %></p>
    <p class="small"><%= paid == 0 ? "None recorded" : String.format("%+.2f%% on %s", BudgetRules.percent(value - paid, paid), Web.rupees(paid)) %></p></section>
</div>

<div class="columns">
  <div>
    <h2>Top spending</h2>
    <% if (byCategory.isEmpty()) { %><p class="card small center">No expenses this month. Press + to add one.</p><% } %>
    <% for (CategoryTotal c : byCategory.subList(0, Math.min(3, byCategory.size()))) { %>
    <div class="card row"><span><i class="dot" style="background:<%= c.color() %>"></i><b><%= Web.escape(c.name()) %></b></span><b><%= Web.rupees(c.spent()) %></b></div>
    <% } %>
  </div>
  <div>
    <h2>Goals</h2>
    <% if (goals.isEmpty()) { %><p class="card small center">No goals yet. <a href="/goals">Set one</a></p><% } %>
    <% for (Goal g : goals.subList(0, Math.min(3, goals.size()))) { double done = BudgetRules.percent(g.saved(), g.target()); %>
    <div class="card"><div class="row"><b><%= Web.escape(g.title()) %></b><b><%= (int) done %>%</b></div>
      <progress class="green" max="100" value="<%= Math.min(100, done) %>"></progress></div>
    <% } %>
  </div>
</div>
<%@ include file="footer.jspf" %>
