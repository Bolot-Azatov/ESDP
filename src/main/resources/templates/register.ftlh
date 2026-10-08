<#import "/spring.ftl" as spring/>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Регистрация</title>
</head>
<body>
<h2>Регистрация</h2>

<@spring.bind "registerForm.*"/>
<#if spring.status.errorMessages?has_content>
    <div style="color: red;">
        <#list spring.status.errorMessages as e>
            <p>${e}</p>
        </#list>
    </div>
</#if>

<form method="post" action="/register">
    <#if _csrf??>
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    </#if>

    <div>
        <label for="name">Имя:</label><br>
        <input type="text" id="name" name="name" value="${(registerForm.name)!''}">
    </div>
    <br>

    <div>
        <label for="lastName">Фамилия:</label><br>
        <input type="text" id="lastName" name="lastName" value="${(registerForm.lastName)!''}">
    </div>
    <br>

    <div>
        <label for="email">Email:</label><br>
        <input type="email" id="email" name="email" value="${(registerForm.email)!''}">
    </div>
    <br>

    <div>
        <label for="password">Пароль:</label><br>
        <input type="password" id="password" name="password">
    </div>
    <br>

    <div>
        <label for="confirmPassword">Подтверждение пароля:</label><br>
        <input type="password" id="confirmPassword" name="confirmPassword">
    </div>
    <br>

    <div>
        <label>
            <input type="checkbox"
                   id="agreement"
                   name="agreement"
                   value="true">

            Я принимаю
            <a href="/legal/offer" target="_blank" rel="noopener">
                оферту
            </a>,
            <a href="/legal/privacy" target="_blank" rel="noopener">
                политику конфиденциальности
            </a>
            и
            <a href="/legal/personal-data" target="_blank" rel="noopener">
                согласие на обработку данных
            </a>
        </label>
    </div>
    <br>

    <button type="submit">Зарегистрироваться</button>
</form>
<p>
    Уже есть аккаунт?
    <a href="/login">Войти</a>
</p>
</body>
</html>