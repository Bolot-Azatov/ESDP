<#macro main title="">
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title} · Brain Ecology</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<#if currentUser?? && !currentUser.isEmailVerified>
    <div class="verify-banner">
        <#if verificationSent??>
            <span>Письмо отправлено</span>
        <#else>
            <span>Подтвердите почту, мы отправили письмо на ${currentUser.email}</span>
        </#if>
        <form method="post" action="/verify/resend">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit">Отправить ещё раз</button>
        </form>
    </div>
</#if>
<header>
    <#if currentUser??>
        <form method="post" action="/logout">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit">Выйти</button>
        </form>
    </#if>
</header>

<main>
    <#nested>
</main>

<footer>
</footer>
</body>
</html>
</#macro>
