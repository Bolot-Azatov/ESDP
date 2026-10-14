<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Вход</title>
</head>
<body>
<h2>Вход</h2>

<#if registered>
    <p style="color: green;">Регистрация прошла успешно. Мы отправили письмо для подтверждения почты. Теперь можно войти</p>
</#if>

<#if reset>
    <p style="color: green;">Пароль изменён. Войдите с новым паролем</p>
</#if>

<#if error>
    <p style="color: red;">Неверный email или пароль</p>
</#if>

<form method="post" action="/login">
    <#if _csrf??>
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    </#if>

    <div>
        <label for="email">Email:</label><br>
        <input type="email" id="email" name="email">
    </div>
    <br>

    <div>
        <label for="password">Пароль:</label><br>
        <input type="password" id="password" name="password">
    </div>
    <br>

    <button type="submit">Войти</button>
</form>

<p><a href="/forgot-password">Забыли пароль?</a></p>
<p><a href="/register">Регистрация</a></p>
</body>
</html>
