<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Подтверждение почты</title>
</head>
<body>
<#if verified>
    <h1>Почта подтверждена</h1>
    <p>Ваш email успешно подтверждён.</p>
    <p>
        <a href="/login">
            <button type="button">Войти</button>
        </a>
    </p>
<#else>
    <h1>Ссылка недействительна или устарела</h1>
    <p>Войдите в аккаунт и запросите письмо повторно.</p>
    <p>
        <a href="/login">
            <button type="button">Войти</button>
        </a>
    </p>
</#if>
</body>
</html>