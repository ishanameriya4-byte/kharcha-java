<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<h1>Settings</h1>
<form class="card" method="post">
  <h2>Profile</h2>
  <%= csrf %><input type="hidden" name="action" value="profile">
  <div class="columns">
    <label>Name <input name="name" maxlength="100" required value="<%= Web.escape(user.name()) %>"></label>
    <label>Monthly income (₹) <input name="income" inputmode="decimal" value="<%= Web.plain(user.income()) %>"></label>
    <label>Monthly budget (₹) <input name="budget" inputmode="decimal" value="<%= Web.plain(user.budget()) %>"></label>
  </div>
  <button>Save profile</button>
</form>
<section class="card">
  <h2>Categories</h2>
  <p class="small">A limit of 0 means no limit.</p>
  <% for (Category c : (List<Category>) request.getAttribute("categories")) { %>
  <div class="row">
    <form class="filters" method="post"><%= csrf %><input type="hidden" name="action" value="saveCategory"><input type="hidden" name="id" value="<%= c.id() %>">
      <input type="color" name="color" aria-label="Colour" value="<%= c.color() %>">
      <input name="name" aria-label="Name" maxlength="100" required value="<%= Web.escape(c.name()) %>">
      <input name="limit" aria-label="Monthly limit" inputmode="decimal" value="<%= Web.plain(c.limit()) %>">
      <button class="second">Save</button></form>
    <form method="post" data-confirm="Delete this category?"><%= csrf %><input type="hidden" name="action" value="deleteCategory"><input type="hidden" name="id" value="<%= c.id() %>"><button class="icon" aria-label="Delete">🗑️</button></form>
  </div>
  <% } %>
  <h2>New category</h2>
  <form class="filters" method="post" id="new-category"><%= csrf %><input type="hidden" name="action" value="addCategory">
    <input type="color" name="color" aria-label="Colour" value="#10B981">
    <input name="name" aria-label="Name" maxlength="100" placeholder="Name" required>
    <input name="limit" aria-label="Monthly limit" inputmode="decimal" placeholder="Monthly limit">
    <button>Add</button></form>
</section>
<form class="card" method="post">
  <h2>Change password</h2>
  <%= csrf %><input type="hidden" name="action" value="password">
  <div class="columns">
    <label>Current password <input type="password" name="current" maxlength="100" autocomplete="current-password" required></label>
    <label>New password <input type="password" name="password" minlength="8" maxlength="100" autocomplete="new-password" required></label>
  </div>
  <button class="second">Change password</button>
</form>
<div class="card row"><button class="second" id="theme" type="button">Light or dark</button>
  <form method="post" action="/logout"><%= csrf %><button class="second">Log out</button></form></div>
<%@ include file="footer.jspf" %>
