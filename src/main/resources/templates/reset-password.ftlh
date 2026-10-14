<#import "/spring.ftl" as spring/>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <title>Новый пароль</title>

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
<h2>Новый пароль</h2>

<form method="post" action="/reset-password">
    <#if _csrf??>
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
    </#if>

    <input type="hidden" name="token" value="${(resetPasswordForm.token)!''}">

    <div>
        <label for="password">Новый пароль:</label><br>
        <input type="password" id="password" name="password">

        <@spring.bind "resetPasswordForm.password"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
    </div>
    <br>

    <div>
        <label for="confirmPassword">Повторите пароль:</label><br>
        <input type="password" id="confirmPassword" name="confirmPassword">

        <@spring.bind "resetPasswordForm.confirmPassword"/>
        <#list spring.status.errorMessages as e>
            <span class="field-error">${e}</span>
        </#list>
    </div>
    <br>

    <button type="submit">Сохранить пароль</button>
</form>
</body>
</html>