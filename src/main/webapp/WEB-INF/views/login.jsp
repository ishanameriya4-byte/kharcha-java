<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<form class="card narrow" method="post">
  <div class="logo">₹</div>
  <h1>Kharcha</h1>
  <p class="small center">Know where your money goes</p>
  <%= csrf %>
  <label>Email <input type="email" name="email" maxlength="100" autocomplete="email" required autofocus></label>
  <label>Password <input type="password" name="password" maxlength="100" autocomplete="current-password" required></label>
  <button>Log in</button>
  <p class="small center">New here? <a href="/signup">Sign up</a></p>
</form>
</main></body></html>
