<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<body>
    <h2>Hello World!</h2>

    <a href="user?name=JohnDoe">GET з параметром name=JohnDoe</a><br><br>

    <form action="user" method="post">
        <input type="text" name="username" placeholder="Enter username" />
        <button type="submit">POST</button>
    </form>
</body>
</html>
