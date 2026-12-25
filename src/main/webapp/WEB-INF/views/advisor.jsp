<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<%
  long spent = (Long) request.getAttribute("spent");
  List<CategoryTotal> byCategory = (List<CategoryTotal>) request.getAttribute("byCategory");
  Map<YearMonth, Long> months = (Map<YearMonth, Long>) request.getAttribute("months");
  long budget = user.budget();
  boolean canForecast = BudgetRules.canForecast(today);
  long forecast = BudgetRules.forecast(spent, today) / 100 * 100;
  double rate = BudgetRules.savingsRate(user.income(), canForecast ? forecast : spent);
  long highest = Math.max(1, Collections.max(months.values()));
%>
<h1>Advisor</h1>
<section class="card">
  <h2>Savings rate</h2>
  <% if (user.income() == 0) { %><p><a href="/settings">Add your monthly income</a> to see this.</p>
  <% } else { %>
  <p class="big <%= rate < 10 ? "loss" : "" %>"><%= Math.round(rate) %>%</p>
  <p class="small"><%= canForecast
      ? "If you keep spending at this pace, the month ends at about " + Web.rupees(forecast) + " of your " + Web.rupees(user.income()) + " income."
      : "So far this month. A forecast appears from the 7th." %></p>
  <% } %>
</section>
<% if (budget == 0) { %><p class="notice">Set a monthly budget in <a href="/settings">Settings</a> to get budget alerts.</p>
<% } else if (spent > budget) { %><p class="notice red">You are <%= Web.rupees(spent - budget) %> over your <%= Web.rupees(budget) %> budget.</p>
<% } else if (canForecast && forecast > budget) { %><p class="notice yellow">At this pace you will pass your <%= Web.rupees(budget) %> budget by about <%= Web.rupees(forecast - budget) %>.</p>
<% } else { %><p class="notice">You are <%= Web.rupees(budget - spent) %> under your <%= Web.rupees(budget) %> budget.</p><% } %>
<% if (!byCategory.isEmpty()) { CategoryTotal top = byCategory.get(0); %>
<p class="notice">Most of your money went to <b><%= Web.escape(top.name()) %></b>: <%= Web.rupees(top.spent()) %>.
  Cutting it by 15% saves <%= Web.rupees(Math.round(top.spent() * 0.15 / 100) * 100) %>.</p><% } %>
<section class="card">
  <h2>Last 6 months</h2>
  <div class="chart">
    <% for (Map.Entry<YearMonth, Long> m : months.entrySet()) { %>
    <div><span><%= m.getValue() == 0 ? "" : Web.rupees(m.getValue() / 100 * 100) %></span>
      <i style="height:<%= m.getValue() * 120 / highest %>px"></i>
      <span><%= m.getKey().format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)) %></span></div>
    <% } %>
  </div>
</section>
<h2>This month by category</h2>
<% if (byCategory.isEmpty()) { %><p class="card small center">No expenses this month.</p><% } %>
<% for (CategoryTotal c : byCategory) { double used = BudgetRules.percent(c.spent(), c.limit()); %>
<section class="card">
  <div class="row"><b><%= Web.escape(c.name()) %></b><span><b><%= Web.rupees(c.spent()) %></b><%= c.limit() > 0 ? " of " + Web.rupees(c.limit()) : "" %></span></div>
  <% if (c.limit() > 0) { %><progress class="<%= Web.level(used) %>" max="100" value="<%= Math.min(100, used) %>"></progress>
  <% } else { %><p class="small"><%= Math.round(BudgetRules.percent(c.spent(), spent)) %>% of spending, no limit set</p><% } %>
</section>
<% } %>
<%@ include file="footer.jspf" %>
