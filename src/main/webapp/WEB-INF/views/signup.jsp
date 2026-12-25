<%@ page pageEncoding="UTF-8" %>
<%@ include file="header.jspf" %>
<form class="card narrow" method="post">
  <h1>Create your account</h1>
  <%= csrf %>
  <label>Name <input name="name" maxlength="100" autocomplete="name" required autofocus></label>
  <label>Email <input type="email" name="email" maxlength="100" autocomplete="email" required></label>
  <label>Password (8 or more characters) <input type="password" name="password" minlength="8" maxlength="100" autocomplete="new-password" required></label>
  <button>Sign up</button>
  <p class="small center">Already have an account? <a href="/login">Log in</a></p>
</form>
</main></body></html>
