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

<header class="site-header">
    <div class="wrap header-inner">

        <a href="/" class="site-logo">
            Brain Ecology
        </a>

        <nav class="site-nav" aria-label="Основное меню">
            <a href="/">Главная</a>
            <a href="/courses">Курсы</a>
            <a href="/about">О школе</a>
            <a href="/expert">Эксперт</a>
            <a href="/#corporate">Для компаний</a>
            <a href="/contacts">Контакты</a>
        </nav>


        <div class="header-actions">
            <#if currentUser??>

                <a href="/cabinet" class="header-cabinet">
                    Мой кабинет
                </a>

                <form method="post" action="/logout">
                    <#if _csrf??>
                        <input type="hidden"
                               name="${_csrf.parameterName}"
                               value="${_csrf.token}"/>
                    </#if>
                    <button type="submit" class="btn btn-primary">
                        Выйти
                    </button>
                </form>

            <#else>

                <a href="/login" class="btn btn-secondary">
                    Войти
                </a>

                <a href="/register" class="btn btn-primary">
                    Регистрация
                </a>

            </#if>
        </div>


    </div>
</header>


<main>
    <#nested>
</main>

<footer>
</footer>
</body>
</html>
</#macro>
