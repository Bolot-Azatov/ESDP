<#import "/spring.ftl" as spring/>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Регистрация</title>

    <style>
        .field-error {
            display: block;
            color: red;
            margin-top: 5px;
            font-size: 14px;
        }
    </style>
</head>
<body>
<h2>Регистрация</h2>

<form method="post" action="/register">
    <#if _csrf??>
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    </#if>

    <div>
        <label for="name">Имя:</label><br>
        <input type="text" id="name" name="name" value="${(registerForm.name)!''}">

        <@spring.bind "registerForm.name"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
    </div>
    <br>

    <div>
        <label for="lastName">Фамилия:</label><br>
        <input type="text" id="lastName" name="lastName" value="${(registerForm.lastName)!''}">

        <@spring.bind "registerForm.lastName"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
    </div>
    <br>

    <div>
        <label for="email">Email:</label><br>
        <input type="email" id="email" name="email" value="${(registerForm.email)!''}">

        <@spring.bind "registerForm.email"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
    </div>
    <br>

    <div>
        <label for="password">Пароль:</label><br>
        <input type="password" id="password" name="password">

        <@spring.bind "registerForm.password"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
    </div>
    <br>

    <div>
        <label for="confirmPassword">Подтверждение пароля:</label><br>
        <input type="password" id="confirmPassword" name="confirmPassword">

        <@spring.bind "registerForm.confirmPassword"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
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

        <@spring.bind "registerForm.agreement"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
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