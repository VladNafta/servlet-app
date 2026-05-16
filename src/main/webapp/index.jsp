<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<body>
    <h2>GET — всі користувачі</h2>
    <a href="user">Показати всіх</a>

    <h2>GET — за id</h2>
    <form action="user" method="get">
        <input type="number" name="id" placeholder="id" />
        <button type="submit">Знайти</button>
    </form>

    <h2>POST — створити</h2>
    <form action="user" method="post">
        <input type="text"  name="username" placeholder="Name"  /><br><br>
        <input type="email" name="email"    placeholder="Email" /><br><br>
        <button type="submit">Створити</button>
    </form>

    <h2>PUT — оновити</h2>
    <input type="number" id="putId"    placeholder="id"    />
    <input type="text"   id="putName"  placeholder="Name"  />
    <input type="text"   id="putEmail" placeholder="Email" />
    <button onclick="updateUser()">Оновити</button>
    <p id="putResult"></p>

    <h2>DELETE — видалити</h2>
    <input type="number" id="deleteId" placeholder="id" />
    <button onclick="deleteUser()">Видалити</button>
    <p id="deleteResult"></p>

    <script>
        function updateUser() {
            const id    = document.getElementById("putId").value;
            const name  = document.getElementById("putName").value;
            const email = document.getElementById("putEmail").value;

            fetch("user?id=" + id + "&username=" + name + "&email=" + email, {
                method: "PUT"
            })
            .then(res => res.json())
            .then(data => document.getElementById("putResult").innerText = JSON.stringify(data));
        }

        function deleteUser() {
            const id = document.getElementById("deleteId").value;

            fetch("user?id=" + id, {
                method: "DELETE"
            })
            .then(res => res.json())
            .then(data => document.getElementById("deleteResult").innerText = JSON.stringify(data));
        }
    </script>
</body>
</html>
