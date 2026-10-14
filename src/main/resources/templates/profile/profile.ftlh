
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Профиль</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>

<h2>Профиль</h2>

<div>
    <p><strong>Имя:</strong> ${profileUser.firstName}</p>

    <p><strong>Фамилия:</strong> ${profileUser.lastName}</p>

    <p><strong>Email:</strong> ${profileUser.email}</p>

    <p><strong>Телефон:</strong>
        <#if profileUser.phone?has_content>
            ${profileUser.phone}
        <#else>
            не указан
        </#if>
    </p>
</div>

<a href="/">На главную</a>

</body>
</html>
