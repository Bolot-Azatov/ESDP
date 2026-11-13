<#import "macros/cabinet.ftlh" as c>
<#import "/spring.ftl" as spring>

<#-- Общие элементы сайта переводятся и внутри /admin.
     Сохраняем аргументы для совместимости с существующими вызовами. -->
<#macro ui key ru backOffice=false>
    <@spring.message key/>
</#macro>


<#macro main title="">


    <#local curatorArea = (currentPath!"")?starts_with("/curator")>
    <#local ruOnly = (currentPath!"")?starts_with("/admin")>
    <#local sideLayout = ruOnly || curatorArea>

    <!DOCTYPE html>
    <html lang="${.lang}">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <title>${title} · Brain Ecology</title>

        <link rel="stylesheet" href="/css/style.css">
        <link rel="stylesheet" href="/css/side-menu.css">
        <link rel="stylesheet" href="/css/lang-switch.css">
    </head>

    <body>

    <#if currentUser?? && !currentUser.isEmailVerified>

        <div class="verify-banner">

            <#if verificationSent??>
                <span>
                    <@ui key="verify.sent"
                    ru="Письмо отправлено"
                    backOffice=ruOnly/>
                </span>

            <#elseif verificationFailed??>
                <span>
                    <@ui key="verify.failed"
                    ru="Не удалось отправить письмо, попробуйте позже"
                    backOffice=ruOnly/>
                </span>

            <#else>
                <span>
                    <@ui key="verify.prompt"
                    ru="Подтвердите почту, мы отправили письмо на"
                    backOffice=ruOnly/>
                    ${currentUser.email}
                </span>
            </#if>

            <form method="post" action="/verify/resend">

                <#if _csrf??>
                    <input type="hidden"
                           name="${_csrf.parameterName}"
                           value="${_csrf.token}"/>
                </#if>

                <button type="submit">
                    <@ui key="verify.resend"
                    ru="Отправить ещё раз"
                    backOffice=ruOnly/>
                </button>

            </form>

        </div>
    </#if>


    <header class="site-header">

        <div class="wrap header-inner">

            <a href="/" class="site-logo">
                Brain Ecology
            </a>

            <input type="checkbox"
                   id="menu-toggle"
                   class="menu-toggle">

            <label for="menu-toggle"
                   class="burger"
                   aria-label="Меню">

                <svg width="24"
                     height="24"
                     viewBox="0 0 24 24"
                     fill="none"
                     stroke="currentColor"
                     stroke-width="2"
                     stroke-linecap="round"
                     aria-hidden="true">

                    <path d="M4 7h16M4 12h16M4 17h16"/>

                </svg>
            </label>


            <div class="site-header__menu" id="site-menu">

                <nav class="site-nav"
                     aria-label="Основное меню">

                    <a href="/">
                        <@ui key="nav.home"
                        ru="Главная"
                        backOffice=ruOnly/>
                    </a>

                    <a href="/courses">
                        <@ui key="nav.courses"
                        ru="Курсы"
                        backOffice=ruOnly/>
                    </a>

                    <a href="/products">
                        <@ui key="nav.products"
                        ru="Продукты"
                        backOffice=ruOnly/>
                    </a>

                    <a href="/blog">
                        <@ui key="nav.blog"
                        ru="Блог"
                        backOffice=ruOnly/>
                    </a>

                    <a href="/about">
                        <@ui key="nav.about"
                        ru="О школе"
                        backOffice=ruOnly/>
                    </a>

                    <a href="/expert">
                        <@ui key="nav.expert"
                        ru="Эксперт"
                        backOffice=ruOnly/>
                    </a>

                    <a href="/corporate">
                        <@ui key="nav.business" ru="Для компаний" backOffice=ruOnly/>
                    </a>

                    <a href="/contacts">
                        <@ui key="nav.contacts"
                        ru="Контакты"
                        backOffice=ruOnly/>
                    </a>

                </nav>


                <div class="header-actions">


                    <#if currentUser??>

                        <a href="/cabinet"
                           class="header-cabinet">

                            <@ui key="nav.cabinet"
                            ru="Мой кабинет"
                            backOffice=ruOnly/>
                        </a>

                        <#if currentUser.role??>

                            <#if currentUser.role.name() == "ADMIN">

                                <a href="/admin"
                                   class="header-cabinet">

                                    <@ui key="nav.admin"
                                    ru="Админка"
                                    backOffice=ruOnly/>
                                </a>

                            </#if>


                            <#if currentUser.role.name() == "CURATOR"
                            || currentUser.role.name() == "ADMIN">

                                <a href="/curator"
                                   class="header-cabinet">

                                    <@ui key="nav.curator"
                                    ru="Кабинет куратора"
                                    backOffice=ruOnly/>
                                </a>

                            </#if>

                        </#if>


                        <form method="post" action="/logout">

                            <#if _csrf??>
                                <input type="hidden"
                                       name="${_csrf.parameterName}"
                                       value="${_csrf.token}"/>
                            </#if>

                            <button type="submit"
                                    class="btn btn-primary">

                                <@ui key="nav.logout"
                                ru="Выйти"
                                backOffice=ruOnly/>

                            </button>

                        </form>


                    <#else>

                        <a href="/login"
                           class="btn btn-secondary">

                            <@ui key="nav.login"
                            ru="Войти"
                            backOffice=ruOnly/>
                        </a>

                        <a href="/register"
                           class="btn btn-primary">

                            <@ui key="nav.register"
                            ru="Регистрация"
                            backOffice=ruOnly/>
                        </a>

                    </#if>

                    <nav class="lang-switch"
                         aria-label="Language">

                        <a href="?lang=ky"
                           data-lang="ky"
                           class="lang-switch__link<#if .lang == 'ky'> is-active</#if>"
                           <#if .lang == 'ky'>aria-current="page"</#if>>
                            КЫР
                        </a>

                        <a href="?lang=ru"
                           data-lang="ru"
                           class="lang-switch__link<#if .lang == 'ru'> is-active</#if>"
                           <#if .lang == 'ru'>aria-current="page"</#if>>
                            РУС
                        </a>

                        <a href="?lang=en"
                           data-lang="en"
                           class="lang-switch__link<#if .lang == 'en'> is-active</#if>"
                           <#if .lang == 'en'>aria-current="page"</#if>>
                            ENG
                        </a>

                    </nav>

                </div>

            </div>

        </div>

    </header>


    <main>

        <#if sideLayout>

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

                            <a href="/admin/products"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/products')> is-active</#if>">
                                ${c.t("admin.menu.products")}
                            </a>

                            <a href="/admin/articles"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/articles')> is-active</#if>">
                                ${c.t("admin.menu.articles")}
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

                            <a href="/admin/stats/revenue"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/stats/revenue')> is-active</#if>">
                                ${c.t("admin.menu.revenue")}
                            </a>

                            <a href="/admin/feedback"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/feedback')> is-active</#if>">
                                ${c.t("admin.menu.feedback")}
                            </a>

                             <a href="/admin/corporate-requests"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/admin/corporate-requests')> is-active</#if>">
                                ${c.t("admin.menu.corporate")}
                             </a>

                            <a href="/" class="side-menu__link side-menu__back">
                                ${c.t("admin.menu.back")}
                            </a>

                        </nav>

                    <#else>

                        <p class="side-menu__title">
                            <@spring.message "curator.menu.title"/>
                        </p>

                        <nav class="side-menu__nav"
                             aria-label="<@spring.message "curator.menu.aria"/>">

                            <a href="/curator"
                               class="side-menu__link<#if (currentPath!"") == '/curator' || (currentPath!"") == '/curator/'> is-active</#if>">
                                <@spring.message "curator.menu.dashboard"/>
                            </a>

                            <a href="/curator/students"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/curator/students')> is-active</#if>">
                                <@spring.message "curator.menu.students"/>
                            </a>

                            <a href="/curator/submissions"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/curator/submissions')> is-active</#if>">
                                <@spring.message "curator.menu.submissions"/>
                            </a>

                            <a href="/curator/questions"
                               class="side-menu__link<#if (currentPath!"")?starts_with('/curator/questions')> is-active</#if>">
                                <@spring.message "curator.menu.questions"/>
                            </a>

                            <a href="/"
                               class="side-menu__link side-menu__back">
                                <@spring.message "curator.menu.toSite"/>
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

                <a class="logo"
                   href="/"
                   aria-label="Brain Ecology">

                    <svg width="42"
                         height="35"
                         viewBox="0 0 48 40"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="2.6"
                         stroke-linecap="round"
                         stroke-linejoin="round"
                         aria-hidden="true">

                        <path d="M22 30H14C7 30 3 25 5 19C2 14 6 8 12 9C13 4 19 2 23 5C26 2 32 2 35 5C40 4 45 9 43 14C46 18 44 24 39 25C38 29 33 31 29 29"/>
                        <path d="M12 9C13 13 17 15 20 13"/>
                        <path d="M23 5C22 9 25 12 28 11"/>
                        <path d="M35 5C34 9 37 12 40 13"/>
                        <path d="M5 19C9 18 12 20 13 24"/>
                        <path d="M19 19C23 16 28 20 33 17"/>
                        <path d="M29 29C27 26 24 26 22 30C21 33 22 36 24 38"/>
                        <path d="M25 33C28 29 33 29 36 31C33 35 28 35 25 33Z"
                              fill="currentColor"/>

                    </svg>

                    <span class="logo__text">
                        <span class="logo__brain">Brain</span>
                        <span class="logo__ecology">Ecology</span>
                    </span>

                </a>

                <p>
                    <@ui key="footer.tagline"
                    ru="Здоровье мозга. Восстановление. Развитие."
                    backOffice=ruOnly/>
                </p>

                <p>
                    <@ui key="footer.countries"
                    ru="Кыргызстан · Россия"
                    backOffice=ruOnly/>
                </p>

            </div>


            <div class="site-footer__col">

                <b>
                    <@ui key="footer.school"
                    ru="Школа"
                    backOffice=ruOnly/>
                </b>

                <a href="/about">
                    <@ui key="nav.about"
                    ru="О школе"
                    backOffice=ruOnly/>
                </a>

                <a href="/expert">
                    <@ui key="footer.aboutExpert"
                    ru="Об эксперте"
                    backOffice=ruOnly/>
                </a>

                <a href="/contacts">
                    <@ui key="nav.contacts"
                    ru="Контакты"
                    backOffice=ruOnly/>
                </a>

            </div>


            <div class="site-footer__col">

                <b>
                    <@ui key="footer.learning"
                    ru="Обучение"
                    backOffice=ruOnly/>
                </b>

                <a href="/courses">
                    <@ui key="footer.allCourses"
                    ru="Все курсы"
                    backOffice=ruOnly/>
                </a>

                <a href="/corporate">
                    <@ui key="nav.business" ru="Для компаний" backOffice=ruOnly/>
                </a>

                <a href="/cabinet">
                    <@ui key="footer.personalAccount"
                    ru="Личный кабинет"
                    backOffice=ruOnly/>
                </a>

            </div>


            <div class="site-footer__col">

                <b>
                    <@ui key="footer.documents"
                    ru="Документы"
                    backOffice=ruOnly/>
                </b>

                <a href="/legal/offer">
                    <@ui key="footer.publicOffer"
                    ru="Публичная оферта"
                    backOffice=ruOnly/>
                </a>

                <a href="/legal/privacy">
                    <@ui key="footer.privacy"
                    ru="Политика конфиденциальности"
                    backOffice=ruOnly/>
                </a>

                <a href="/legal/personal-data">
                    <@ui key="footer.personalData"
                    ru="Согласие на обработку данных"
                    backOffice=ruOnly/>
                </a>

            </div>

        </div>

    </footer>

    <script>
        document.querySelectorAll(
            ".lang-switch__link[data-lang]"
        ).forEach(function (link) {

            const url = new URL(window.location.href);

            url.searchParams.set("lang", link.dataset.lang);

            link.href =
                url.pathname + url.search + url.hash;
        });
    </script>

    </body>
    </html>

</#macro>


<#macro auth title="" tab="">

    <!DOCTYPE html>
    <html lang="${.lang}">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport"
              content="width=device-width, initial-scale=1">

        <title>${title} · Brain Ecology</title>

        <link rel="stylesheet" href="/css/style.css">
        <link rel="stylesheet" href="/css/lang-switch.css">
    </head>

    <body>

    <main class="auth">

        <section class="auth__brand">

            <a href="/" class="logo logo--light">
                Brain Ecology
            </a>

            <div class="auth__promo">

                <h1>
                    <@spring.message "auth.layout.heading"/>
                </h1>

                <p>
                    <@spring.message "auth.layout.description"/>
                </p>

                <ul class="auth__perks">

                    <li>
                        <@spring.message "auth.layout.perk1"/>
                    </li>

                    <li>
                        <@spring.message "auth.layout.perk2"/>
                    </li>

                    <li>
                        <@spring.message "auth.layout.perk3"/>
                    </li>

                </ul>

            </div>

            <span class="auth__slogan">
            <@spring.message "auth.layout.slogan"/>
        </span>

        </section>


        <section class="auth__form-wrap">

            <div class="auth__card">

                <nav class="lang-switch"
                     aria-label="Language"
                     style="justify-content: flex-end;
                        margin-bottom: 16px;">

                    <a href="?lang=ky"
                       data-lang="ky"
                       class="lang-switch__link<#if .lang == 'ky'> is-active</#if>">
                        КЫР
                    </a>

                    <a href="?lang=ru"
                       data-lang="ru"
                       class="lang-switch__link<#if .lang == 'ru'> is-active</#if>">
                        РУС
                    </a>

                    <a href="?lang=en"
                       data-lang="en"
                       class="lang-switch__link<#if .lang == 'en'> is-active</#if>">
                        ENG
                    </a>

                </nav>

                <nav class="tabs" aria-label="Authentication">

                    <a href="/login"
                       class="tabs__btn"
                       <#if tab == "login">aria-current="page"</#if>>

                        <@spring.message "auth.layout.login"/>

                    </a>

                    <a href="/register"
                       class="tabs__btn"
                       <#if tab == "register">aria-current="page"</#if>>

                        <@spring.message "auth.layout.register"/>

                    </a>

                </nav>

                <#nested>

            </div>

        </section>

    </main>

    <script>
        document.querySelectorAll(
            ".lang-switch__link[data-lang]"
        ).forEach(function (link) {

            const url = new URL(window.location.href);

            url.searchParams.set("lang", link.dataset.lang);

            link.href =
                url.pathname + url.search + url.hash;
        });
    </script>

    </body>
    </html>

</#macro>
