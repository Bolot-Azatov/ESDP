<#import "/spring.ftl" as spring>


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

<hr>

<h3>Редактирование профиля</h3>

<#if profileSaved?? && profileSaved>
    <p style="color: green;">Профиль обновлён</p>
</#if>

<form method="post" action="/cabinet/profile">

    <input type="hidden"
           name="${_csrf.parameterName}"
           value="${_csrf.token}">

    <div>
        <label for="name">Имя</label>

        <@spring.bind "profileForm.name"/>
        <input type="text"
               id="name"
               name="name"
               value="${spring.status.value}">

        <#list spring.status.errorMessages as error>
            <p style="color: red;">${error}</p>
        </#list>
    </div>

    <div>
        <label for="lastName">Фамилия</label>

        <@spring.bind "profileForm.lastName"/>
        <input type="text"
               id="lastName"
               name="lastName"
               value="${spring.status.value}">

        <#list spring.status.errorMessages as error>
            <p style="color: red;">${error}</p>
        </#list>
    </div>

    <div>
        <label for="phone">Телефон</label>

        <@spring.bind "profileForm.phone"/>
        <input type="text"
               id="phone"
               name="phone"
               value="${spring.status.value!''}">

        <#list spring.status.errorMessages as error>
            <p style="color: red;">${error}</p>
        </#list>
    </div>

    <button type="submit">Сохранить</button>
</form>

<br>

<a href="/">На главную</a>

</body>
</html>
