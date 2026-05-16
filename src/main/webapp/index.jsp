<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<body>
    <h2>Hello World!</h2>

    <a href="user?name=JohnDoe">GET — отримати список users</a><br><br>

    <h3>Додати user</h3>
    <form action="user" method="post">
        <input type="text"  name="username" placeholder="Name"  /><br><br>
        <input type="email" name="email"    placeholder="Email" /><br><br>
        <button type="submit">POST</button>
    </form>
</body>
</html>
