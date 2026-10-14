<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Восстановление пароля</title>
</head>
<body>
<h2>Восстановление пароля</h2>

<p>Введите email, который вы указали при регистрации. Мы отправим на него ссылку для смены пароля.</p>

<form method="post" action="/forgot-password">
    <#if _csrf??>
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    </#if>

    <div>
        <label for="email">Email:</label><br>
        <input type="email" id="email" name="email">

        <#if emailError??>
            <p style="color: red;">${emailError}</p>
        </#if>
    </div>
    <br>

    <button type="submit">Отправить ссылку</button>
</form>

<p><a href="/login">Вернуться ко входу</a></p>
</body>
</html>