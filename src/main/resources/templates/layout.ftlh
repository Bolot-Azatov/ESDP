<#import "macros/cabinet.ftlh" as c>

<#macro main title="">
    <!DOCTYPE html>
    <html lang="<#if (currentPath!"")?starts_with("/admin")>${c.lang()}<#else>ru</#if>">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>${title} · Brain Ecology</title>
        <link rel="stylesheet" href="/css/style.css">
        <link rel="stylesheet" href="/css/side-menu.css">
    </head>
    <body>
    <#if currentUser?? && !currentUser.isEmailVerified>
        <div class="verify-banner">
            <#if verificationSent??>
                <span>Письмо отправлено</span>
            <#elseif verificationFailed??>
                <span>Не удалось отправить письмо, попробуйте позже</span>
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

            <input type="checkbox" id="menu-toggle" class="menu-toggle">
            <label for="menu-toggle" class="burger" aria-label="Меню">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
            </label>

            <div class="site-header__menu" id="site-menu">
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


                        <#if currentUser.role??>

                            <#if currentUser.role.name() == "ADMIN">
                                <a href="/admin" class="header-cabinet">
                                    Админка
                                </a>
                            </#if>

                            <#if currentUser.role.name() == "CURATOR"
                            || currentUser.role.name() == "ADMIN">
                                <a href="/curator" class="header-cabinet">
                                    Кабинет куратора
                                </a>
                            </#if>

                        </#if>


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

        </div>
    </header>



    <main>
        <#if (currentPath!"")?starts_with("/admin") || (currentPath!"")?starts_with("/curator")>

            <div class="side-layout">

                <aside class="side-menu">

                    <#if (currentPath!"")?starts_with("/admin")>

                        <p class="side-menu__title">
                            ${c.t("admin.menu.title")}
                        </p>

                        <nav class="side-menu__nav" aria-label="${c.t("admin.menu.aria")}">

                            <a href="/admin"
                               class="side-menu__link<#if (currentPath!"") == '/admin' || (currentPath!"") == '/admin/'> is-active</#if>">
                                ${c.t("admin.menu.dashboard")}
                            </a>

                            <a href="/admin/courses"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/courses')> is-active</#if>">
                                ${c.t("admin.menu.courses")}
                            </a>

                            <a href="/admin/users"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/users')> is-active</#if>">
                                ${c.t("admin.menu.users")}
                            </a>

                            <a href="/admin/enrollments"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/enrollments')> is-active</#if>">
                                ${c.t("admin.menu.enrollments")}
                            </a>

                            <a href="/admin/orders"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/orders')> is-active</#if>">
                                ${c.t("admin.menu.orders")}
                            </a>

                            <a href="/admin/feedback"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/feedback')> is-active</#if>">
                                ${c.t("admin.menu.feedback")}
                            </a>

                            <a href="/" class="side-menu__link side-menu__back">
                                ${c.t("admin.menu.back")}
                            </a>

                        </nav>

                        <p class="side-menu__title side-menu__lang-title">
                            ${c.t("admin.menu.uiLang")}
                        </p>

                        <@c.langSwitch/>

                    <#else>

                        <p class="side-menu__title">
                            Кабинет куратора
                        </p>

                        <nav class="side-menu__nav" aria-label="Меню куратора">

                            <a href="/curator"
                               class="side-menu__link<#if (currentPath!"") == '/curator' || (currentPath!"") == '/curator/'> is-active</#if>">
                                Обзор
                            </a>

                            <a href="/curator/students"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/curator/students')> is-active</#if>">
                                Мои ученики
                            </a>

                            <a href="/curator/submissions"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/curator/submissions')> is-active</#if>">
                                Задания
                            </a>

                            <a href="/curator/questions"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/curator/questions')> is-active</#if>">
                                Вопросы
                            </a>

                            <a href="/" class="side-menu__link side-menu__back">
                                ← На сайт
                            </a>

                        </nav>

                    </#if>

                </aside>

                <div class="side-content">
                    <#nested>
                </div>

            </div>

        <#else>
            <#nested>
        </#if>
    </main>


    <footer class="site-footer" id="footer">
        <div class="container site-footer__inner">
            <div class="site-footer__brand">
                <a class="logo" href="/" aria-label="Brain Ecology">
                    <svg width="42" height="35" viewBox="0 0 48 40" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 30H14C7 30 3 25 5 19C2 14 6 8 12 9C13 4 19 2 23 5C26 2 32 2 35 5C40 4 45 9 43 14C46 18 44 24 39 25C38 29 33 31 29 29"/><path d="M12 9C13 13 17 15 20 13"/><path d="M23 5C22 9 25 12 28 11"/><path d="M35 5C34 9 37 12 40 13"/><path d="M5 19C9 18 12 20 13 24"/><path d="M19 19C23 16 28 20 33 17"/><path d="M29 29C27 26 24 26 22 30C21 33 22 36 24 38"/><path d="M25 33C28 29 33 29 36 31C33 35 28 35 25 33Z" fill="currentColor"/></svg>
                    <span class="logo__text"><span class="logo__brain">Brain</span><span class="logo__ecology">Ecology</span></span>
                </a>
                <p>Здоровье мозга. Восстановление. Развитие.</p>
                <p>Кыргызстан · Россия</p>
            </div>
            <div class="site-footer__col">
                <b>Школа</b>
                <a href="/about">О школе</a>
                <a href="/expert">Об эксперте</a>
                <a href="/contacts">Контакты</a>
            </div>
            <div class="site-footer__col">
                <b>Обучение</b>
                <a href="/courses">Все курсы</a>
                <a href="/#corporate">Для компаний</a>
                <a href="/cabinet">Личный кабинет</a>
            </div>
            <div class="site-footer__col">
                <b>Документы</b>
                <a href="/legal/offer">Публичная оферта</a>
                <a href="/legal/privacy">Политика конфиденциальности</a>
                <a href="/legal/personal-data">Согласие на обработку данных</a>
            </div>
        </div>
    </footer>
    </body>
    </html>
</#macro>

<#macro auth title="" tab="">
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${title} · Brain Ecology</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<main class="auth">

    <section class="auth__brand">
        <a href="/" class="logo logo--light">
            Brain Ecology
        </a>

        <div class="auth__promo">
            <h1>Один аккаунт — для сайта и обучения</h1>
            <p>Купили курс на сайте — он сразу появится в личном кабинете. Повторно регистрироваться не нужно.</p>
            <ul class="auth__perks">
                <li>Курсы, задания и прогресс в одном месте</li>
                <li>Связь с куратором</li>
                <li>Обучение продолжается с того места, где вы остановились</li>
            </ul>
        </div>

        <span class="auth__slogan">Здоровье мозга. Восстановление. Развитие.</span>
    </section>

    <section class="auth__form-wrap">
        <div class="auth__card">
            <nav class="tabs" aria-label="Вход или регистрация">
                <a href="/login" class="tabs__btn" <#if tab == "login">aria-current="page"</#if>>Вход</a>
                <a href="/register" class="tabs__btn" <#if tab == "register">aria-current="page"</#if>>Регистрация</a>
            </nav>

            <#nested>
        </div>
    </section>

</main>
</body>
</html>
</#macro>