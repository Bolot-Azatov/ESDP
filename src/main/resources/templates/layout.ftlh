<#import "macros/cabinet.ftlh" as c>
<#import "/spring.ftl" as spring>
<#import "macros/brand.ftlh" as b>
<#import "macros/payments.ftlh" as pay>


<#macro legalLine>
    <#assign legalPhone = springMacroRequestContext.getMessage("footer.legal.phone")>
    <span><@spring.message "footer.legal.seller"/></span>
    <span><@spring.message "footer.legal.inn"/></span>
    <span><@spring.message "footer.legal.address"/></span>
    <#if !legalPhone?trim?starts_with("[")>
        <a href="tel:${legalPhone?replace(" ", "")}">${legalPhone}</a>
    </#if>
    <a href="mailto:<@spring.message "footer.legal.email"/>"><@spring.message "footer.legal.email"/></a>
</#macro>

<#macro ui key ru backOffice=false>
    <@spring.message key/>
</#macro>


<#macro main title="" redesign=false pages=false styles=[] scripts=[]>


    <#local curatorArea = (currentPath!"")?starts_with("/curator")>
    <#local ruOnly = (currentPath!"")?starts_with("/admin")>
    <#local sideLayout = ruOnly || curatorArea>

    <!DOCTYPE html>
    <html lang="${.lang}">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <#if ruOnly && _csrf??>
            <meta name="_csrf" content="${_csrf.token}">
            <meta name="_csrf_header" content="${_csrf.headerName}">
        </#if>

        <title>${title} · Brain Ecology</title>

        <#if redesign>
            <link rel="preconnect" href="https://fonts.googleapis.com">
            <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
            <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&display=swap" rel="stylesheet">
            <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
            <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet" integrity="sha384-XGjxtQfXaH2tnPFa9x+ruJTuLE3Aa6LhHSWRr1XeTyhezb4abCG4ccI5AkVDxqC+" crossorigin="anonymous">
            <link href="/css/redesign/site.css" rel="stylesheet">
            <#if pages>
                <link href="/css/redesign/pages.css" rel="stylesheet">
            </#if>
            <link href="/css/redesign/brand.css" rel="stylesheet">
            <#list styles as style>
                <link href="${style}" rel="stylesheet">
            </#list>
            <link rel="icon" type="image/svg+xml" href="/images/brand/favicon.svg">
        <#else>
            <link rel="stylesheet" href="/css/style.css">
            <link rel="stylesheet" href="/css/side-menu.css">
            <link rel="stylesheet" href="/css/lang-switch.css">
        </#if>
    </head>

    <body>

    <#if redesign>
        <@redesignHeader/>

        <main>
            <#nested>
        </main>

        <@redesignFooter/>
    <#else>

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
                       aria-label="<@spring.message "nav.menu"/>">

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
                         aria-label="<@spring.message "nav.menu"/>">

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
                        ru="Здоровье мозга. Восстановление. Оздоровление. Развитие."
                        backOffice=ruOnly/>
                    </p>

                    <p>
                        <@ui key="footer.countries"
                        ru="Кыргызстан · Россия"
                        backOffice=ruOnly/>
                    </p>

                    <@pay.logos/>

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

                    <a href="/blog">
                        <@ui key="footer.knowledgeBase" ru="База знаний" backOffice=ruOnly/>
                    </a>

                    <a href="/products">
                        <@ui key="footer.extraProducts" ru="Дополнительные продукты" backOffice=ruOnly/>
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

            <div class="container site-footer__legal">
                <@legalLine/>
            </div>

        </footer>

    </#if>

    <#if !redesign>
        <script src="/js/redesign/common.js"></script>
    </#if>

    <#if redesign>
        <script src="/js/vendor/bootstrap/bootstrap.bundle.min.js"></script>
        <script src="/js/redesign/common.js"></script>
    <#if pages>
        <script src="/js/redesign/pages.js"></script>
    </#if>
    <#list scripts as script>
        <script src="${script}"></script>
    </#list>
    </#if>

    </body>
    </html>

</#macro>


<#macro navLink href key active>
    <li class="nav-item">
        <a class="nav-link<#if active> active</#if>" href="${href}"<#if active> aria-current="page"</#if>>
            <@spring.message key/>
        </a>
    </li>
</#macro>


<#macro redesignHeader>

    <#local path = currentPath!"">
    <#local coursesActive = path?starts_with("/courses") || path?starts_with("/products")>

    <div class="scroll-progress" id="scrollProgress"></div>

    <div class="fixed-top">

        <#if currentUser?? && !currentUser.isEmailVerified>
            <div class="be-verify">
                <div class="container">
                    <span>
                        <i class="bi bi-envelope-exclamation"></i>
                        <#if verificationSent??>
                            <@spring.message "verify.sent"/>
                        <#elseif verificationFailed??>
                            <@spring.message "verify.failed"/>
                        <#else>
                            <@spring.message "verify.prompt"/> ${currentUser.email}
                        </#if>
                    </span>

                    <form method="post" action="/verify/resend">
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        </#if>
                        <button type="submit" class="btn btn-sm btn-outline-dark">
                            <@spring.message "verify.resend"/>
                        </button>
                    </form>
                </div>
            </div>
        </#if>

        <nav class="navbar navbar-expand-xl be-nav" id="mainNav">
            <div class="container">

                <a class="navbar-brand" href="/">
                    <@b.logo/>
                </a>

                <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navMenu"
                        aria-controls="navMenu" aria-expanded="false" aria-label="<@spring.message "nav.menu"/>">
                    <i class="bi bi-list"></i>
                </button>

                <div class="collapse navbar-collapse" id="navMenu">

                    <ul class="navbar-nav mx-auto">

                        <@navLink href="/" key="nav.home" active=(path == "/")/>

                        <li class="nav-item dropdown">
                            <a id="coursesDropdown" class="nav-link dropdown-toggle<#if coursesActive> active</#if>" href="/courses" role="button"
                               data-bs-toggle="dropdown" data-bs-display="static" aria-expanded="false" aria-controls="coursesDropdownMenu"<#if coursesActive> aria-current="page"</#if>>
                                <@spring.message "nav.courses"/>
                            </a>
                            <ul class="dropdown-menu" id="coursesDropdownMenu" aria-labelledby="coursesDropdown">
                                <li>
                                    <a class="dropdown-item" href="/courses">
                                        <i class="bi bi-journal-bookmark"></i>
                                        <span>
                                            <@spring.message "footer.allCourses"/>
                                            <small><@spring.message "nav.courses.hint"/></small>
                                        </span>
                                    </a>
                                </li>
                                <li>
                                    <a class="dropdown-item" href="/products">
                                        <i class="bi bi-box-seam"></i>
                                        <span>
                                            <@spring.message "nav.products"/>
                                            <small><@spring.message "nav.products.hint"/></small>
                                        </span>
                                    </a>
                                </li>
                            </ul>
                        </li>

                        <@navLink href="/about" key="nav.about" active=path?starts_with("/about")/>
                        <@navLink href="/expert" key="nav.expert" active=path?starts_with("/expert")/>
                        <@navLink href="/corporate" key="nav.business" active=path?starts_with("/corporate")/>
                        <@navLink href="/blog" key="nav.blog" active=path?starts_with("/blog")/>
                        <@navLink href="/contacts" key="nav.contacts" active=path?starts_with("/contacts")/>

                    </ul>

                    <div class="d-flex flex-wrap align-items-center gap-2">

                        <div class="lang-switch" aria-label="Language">
                            <a href="?lang=ky" data-lang="ky"<#if .lang == "ky"> class="active" aria-current="true"</#if>>КЫР</a>
                            <a href="?lang=ru" data-lang="ru"<#if .lang == "ru"> class="active" aria-current="true"</#if>>РУС</a>
                            <a href="?lang=en" data-lang="en"<#if .lang == "en"> class="active" aria-current="true"</#if>>ENG</a>
                        </div>

                        <#if currentUser??>

                            <div class="dropdown">
                                <button class="btn btn-sm btn-light dropdown-toggle" type="button"
                                        data-bs-toggle="dropdown" aria-expanded="false">
                                    <i class="bi bi-person-circle"></i>
                                    <@spring.message "nav.cabinet"/>
                                </button>
                                <ul class="dropdown-menu dropdown-menu-end">
                                    <li>
                                        <a class="dropdown-item" href="/cabinet">
                                            <i class="bi bi-grid"></i>
                                            <span><@spring.message "nav.cabinet"/></span>
                                        </a>
                                    </li>
                                    <#if currentUser.role?? && currentUser.role.name() == "ADMIN">
                                        <li>
                                            <a class="dropdown-item" href="/admin">
                                                <i class="bi bi-gear"></i>
                                                <span><@spring.message "nav.admin"/></span>
                                            </a>
                                        </li>
                                    </#if>
                                    <#if currentUser.role?? && (currentUser.role.name() == "CURATOR" || currentUser.role.name() == "ADMIN")>
                                        <li>
                                            <a class="dropdown-item" href="/curator">
                                                <i class="bi bi-people"></i>
                                                <span><@spring.message "nav.curator"/></span>
                                            </a>
                                        </li>
                                    </#if>
                                    <li><hr class="dropdown-divider"></li>
                                    <li>
                                        <form method="post" action="/logout" class="m-0">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <button type="submit" class="dropdown-item">
                                                <i class="bi bi-box-arrow-right"></i>
                                                <span><@spring.message "nav.logout"/></span>
                                            </button>
                                        </form>
                                    </li>
                                </ul>
                            </div>

                        <#else>

                            <a href="/login" class="btn btn-sm btn-outline-light">
                                <@spring.message "nav.login"/>
                            </a>
                            <a href="/register" class="btn btn-sm btn-light">
                                <@spring.message "nav.register"/>
                            </a>

                        </#if>

                    </div>

                </div>

            </div>
        </nav>

    </div>

</#macro>


<#macro redesignFooter>

    <footer class="footer">
        <div class="container">
            <div class="row g-4">

                <div class="col-lg-4">
                    <a href="/" class="footer__brand"><@b.logo/></a>
                    <p class="mt-3 mb-1"><@spring.message "footer.tagline"/></p>
                    <p><@spring.message "footer.countries"/></p>
                    <@pay.logos/>
                </div>

                <div class="col-6 col-lg-2 offset-lg-1">
                    <h6><@spring.message "footer.school"/></h6>
                    <a href="/about"><@spring.message "nav.about"/></a>
                    <a href="/expert"><@spring.message "footer.aboutExpert"/></a>
                    <a href="/contacts"><@spring.message "nav.contacts"/></a>
                </div>

                <div class="col-6 col-lg-2">
                    <h6><@spring.message "footer.learning"/></h6>
                    <a href="/courses"><@spring.message "footer.allCourses"/></a>
                    <a href="/products"><@spring.message "footer.extraProducts"/></a>
                    <a href="/blog"><@spring.message "footer.knowledgeBase"/></a>
                    <a href="/corporate"><@spring.message "nav.business"/></a>
                    <a href="/cabinet"><@spring.message "footer.personalAccount"/></a>
                </div>

                <div class="col-lg-3">
                    <h6><@spring.message "footer.documents"/></h6>
                    <a href="/legal/offer"><@spring.message "footer.publicOffer"/></a>
                    <a href="/legal/privacy"><@spring.message "footer.privacy"/></a>
                    <a href="/legal/personal-data"><@spring.message "footer.personalData"/></a>
                </div>

            </div>

            <div class="footer__bottom d-flex flex-wrap justify-content-between gap-2">
                <span>© ${.now?string("yyyy")} <@spring.message "site.name"/>. <@spring.message "footer.rights"/></span>
            </div>
            <div class="footer__legal">
                <@legalLine/>
            </div>
        </div>
    </footer>

    <button class="to-top" id="toTop" type="button" aria-label="<@spring.message "nav.toTop"/>">
        <i class="bi bi-arrow-up"></i>
    </button>

</#macro>


<#macro auth title="" tab="" status=false>

    <!DOCTYPE html>
    <html lang="${.lang}">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <title>${title} · Brain Ecology</title>

        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&display=swap" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet" integrity="sha384-XGjxtQfXaH2tnPFa9x+ruJTuLE3Aa6LhHSWRr1XeTyhezb4abCG4ccI5AkVDxqC+" crossorigin="anonymous">
        <link href="/css/redesign/site.css" rel="stylesheet">
        <link href="/css/redesign/brand.css" rel="stylesheet">
        <link href="/css/redesign/auth.css" rel="stylesheet">
        <link rel="icon" type="image/svg+xml" href="/images/brand/favicon.svg">
    </head>

    <body class="auth-body">

    <main class="auth">

        <section class="auth-brand">
            <canvas id="authCanvas" aria-hidden="true"></canvas>
            <a href="/" class="auth-brand__logo"><@b.logo/></a>

            <div class="auth-brand__main">
                <h1><@spring.message "auth.layout.heading"/></h1>
                <p class="auth-brand__lead"><@spring.message "auth.layout.description"/></p>
                <ul class="auth-perks">
                    <li class="glass"><i class="bi bi-grid-1x2"></i> <@spring.message "auth.layout.perk1"/></li>
                    <li class="glass"><i class="bi bi-chat-heart"></i> <@spring.message "auth.layout.perk2"/></li>
                    <li class="glass"><i class="bi bi-skip-forward"></i> <@spring.message "auth.layout.perk3"/></li>
                </ul>
            </div>

            <span class="auth-brand__slogan"><@spring.message "auth.layout.slogan"/></span>
        </section>

        <section class="auth-main">
            <div class="auth-top">
                <a href="/" class="auth-back"><i class="bi bi-arrow-left"></i> <@spring.message "auth.layout.back"/></a>
                <nav class="lang-switch" aria-label="Language">
                    <a href="?lang=ky" data-lang="ky"<#if .lang == "ky"> class="active" aria-current="true"</#if>>КЫР</a>
                    <a href="?lang=ru" data-lang="ru"<#if .lang == "ru"> class="active" aria-current="true"</#if>>РУС</a>
                    <a href="?lang=en" data-lang="en"<#if .lang == "en"> class="active" aria-current="true"</#if>>ENG</a>
                </nav>
            </div>

            <div class="auth-card<#if status> auth-card--status</#if>">
                <#if tab == "login" || tab == "register">
                    <nav class="auth-tabs" data-active="${tab}" aria-label="<@spring.message "auth.layout.tabs"/>">
                        <span class="auth-tabs__indicator"></span>
                        <a href="/login"<#if tab == "login"> aria-current="page"<#else> data-tab-link</#if>><@spring.message "auth.layout.login"/></a>
                        <a href="/register"<#if tab == "register"> aria-current="page"<#else> data-tab-link</#if>><@spring.message "auth.layout.register"/></a>
                    </nav>
                </#if>

                <#nested>
            </div>
        </section>

    </main>

    <script src="/js/vendor/bootstrap/bootstrap.bundle.min.js"></script>
    <script src="/js/redesign/common.js"></script>
    <script src="/js/redesign/auth.js"></script>
    </body>
    </html>

</#macro>


<#macro pwToggle id>
    <button type="button" class="pw-toggle" data-pw-toggle="${id}"
            aria-label="<@spring.message "auth.password.show"/>"
            data-label-show="<@spring.message "auth.password.show"/>"
            data-label-hide="<@spring.message "auth.password.hide"/>"><i class="bi bi-eye"></i></button>
</#macro>
