
<#import "/spring.ftl" as spring>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Регистрация · Brain Ecology</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>

<div class="registration-form">

    <h2>Регистрация</h2>

    <form method="post" action="/register">

        <#if _csrf??>
            <input type="hidden"
                   name="${_csrf.parameterName}"
                   value="${_csrf.token}">
        </#if>

        <div class="form-group">
            <label for="name">Имя:</label>
            <input type="text"
                   id="name"
                   name="name"
                   value="${(registerForm.name)!''}">

            <@spring.bind "registerForm.name"/>
            <#list spring.status.errorMessages as e>
                <span class="field-error">${e}</span>
            </#list>
        </div>

        <div class="form-group">
            <label for="lastName">Фамилия:</label>
            <input type="text"
                   id="lastName"
                   name="lastName"
                   value="${(registerForm.lastName)!''}">

            <@spring.bind "registerForm.lastName"/>
            <#list spring.status.errorMessages as e>
                <span class="field-error">${e}</span>
            </#list>
        </div>

        <div class="form-group">
            <label for="email">Email:</label>
            <input type="email"
                   id="email"
                   name="email"
                   value="${(registerForm.email)!''}">

            <@spring.bind "registerForm.email"/>
            <#list spring.status.errorMessages as e>
                <span class="field-error">${e}</span>
            </#list>
        </div>

        <div class="form-group">
            <label for="password">Пароль:</label>
            <input type="password"
                   id="password"
                   name="password">

            <@spring.bind "registerForm.password"/>
            <#list spring.status.errorMessages as e>
                <span class="field-error">${e}</span>
            </#list>
        </div>

        <div class="form-group">
            <label for="confirmPassword">
                Подтверждение пароля:
            </label>
            <input type="password"
                   id="confirmPassword"
                   name="confirmPassword">

            <@spring.bind "registerForm.confirmPassword"/>
            <#list spring.status.errorMessages as e>
                <span class="field-error">${e}</span>
            </#list>
        </div>

        <div class="form-group">
            <label class="agreement-label">
                <input type="checkbox"
                       id="agreement"
                       name="agreement"
                       value="true"
                       <#if (registerForm.agreement)!false>checked</#if>>

                Я принимаю
                <a href="/legal/offer"
                   target="_blank"
                   rel="noopener">оферту</a>,
                <a href="/legal/privacy"
                   target="_blank"
                   rel="noopener">политику конфиденциальности</a>
                и
                <a href="/legal/personal-data"
                   target="_blank"
                   rel="noopener">согласие на обработку данных</a>
            </label>

            <@spring.bind "registerForm.agreement"/>
            <#list spring.status.errorMessages as e>
                <span class="field-error">${e}</span>
            </#list>
        </div>

        <button type="submit" class="btn btn-primary">
            Зарегистрироваться
        </button>

    </form>

    <p>
        Уже есть аккаунт?
        <a href="/login">Войти</a>
    </p>

</div>

</body>
</html>
