<#--&lt;#&ndash; Текст из messages/cabinet_*.properties на языке пользователя (118.4):-->
<#--     ${c.t("cabinet.menu.home")}, с параметрами — ${c.t("cabinet.home.module", 1, 5)} &ndash;&gt;-->
<#--<#function t code args...>-->
<#--    <#if args?has_content>-->
<#--        <#return springMacroRequestContext.getMessage(code, args)>-->
<#--    </#if>-->
<#--    <#return springMacroRequestContext.getMessage(code)>-->
<#--</#function>-->

<#--<#function lang>-->
<#--    <#return springMacroRequestContext.locale.language>-->
<#--</#function>-->

<#--<#macro langSwitch>-->
<#--    <nav class="cab-lang" aria-label="${t("cabinet.lang.aria")}">-->
<#--        <#list {"ru": "Русский", "ky": "Кыргызча", "en": "English"} as code, name>-->
<#--            <a href="?lang=${code}" lang="${code}" title="${name}"-->
<#--               class="cab-lang__item<#if lang() == code> is-active</#if>"<#if lang() == code> aria-current="true"</#if>>${code?upper_case}</a>-->
<#--        </#list>-->
<#--    </nav>-->
<#--</#macro>-->

<#--<#macro cabinet title="" active="" css="">-->
<#--    <!DOCTYPE html>-->
<#--    <html lang="${lang()}">-->
<#--    <head>-->
<#--        <meta charset="UTF-8">-->
<#--        <meta name="viewport" content="width=device-width, initial-scale=1">-->
<#--        <title>${title} · Brain Ecology</title>-->
<#--        <link rel="stylesheet" href="/css/style.css">-->
<#--        <link rel="stylesheet" href="/css/practices.css">-->
<#--        <#if css?has_content>-->
<#--            <link rel="stylesheet" href="/css/${css}">-->
<#--        </#if>-->
<#--    </head>-->
<#--    <body>-->
<#--    <div class="cab">-->
<#--        <input type="checkbox" id="cab-toggle" class="cab-toggle">-->

<#--        <aside class="cab-side" id="cab-menu">-->
<#--            <a class="logo" href="/" aria-label="${t("cabinet.logo.aria")}">-->
<#--                <svg width="40" height="34" viewBox="0 0 48 40" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 30H14C7 30 3 25 5 19C2 14 6 8 12 9C13 4 19 2 23 5C26 2 32 2 35 5C40 4 45 9 43 14C46 18 44 24 39 25C38 29 33 31 29 29"/><path d="M12 9C13 13 17 15 20 13"/><path d="M23 5C22 9 25 12 28 11"/><path d="M35 5C34 9 37 12 40 13"/><path d="M5 19C9 18 12 20 13 24"/><path d="M19 19C23 16 28 20 33 17"/><path d="M29 29C27 26 24 26 22 30C21 33 22 36 24 38"/><path d="M25 33C28 29 33 29 36 31C33 35 28 35 25 33Z" fill="currentColor"/></svg>-->
<#--                <span class="logo__text"><span class="logo__brain">Brain</span><span class="logo__ecology">Ecology</span></span>-->
<#--            </a>-->

<#--            <nav class="cab-nav" aria-label="${t("cabinet.menu.aria")}">-->
<#--                <a href="/cabinet" <#if active == "home">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 11l8-7 8 7v9h-5v-6H9v6H4z"/></svg>-->
<#--                    ${t("cabinet.menu.home")}-->
<#--                </a>-->
<#--                <a href="/cabinet/courses" <#if active == "courses">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 5h6a3 3 0 0 1 3 3v12a2 2 0 0 0-2-2H4z"/><path d="M20 5h-5a2 2 0 0 0-2 2"/><path d="M13 20a2 2 0 0 1 2-2h5V5"/></svg>-->
<#--                    ${t("cabinet.menu.courses")}-->
<#--                </a>-->
<#--                <a href="/cabinet/progress" <#if active == "progress">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/></svg>-->
<#--                    ${t("cabinet.menu.progress")}-->
<#--                </a>-->

<#--                <a href="/cabinet/certificates"-->
<#--                   <#if active == "certificates">class="is-active" aria-current="page"</#if>>-->

<#--                    <svg width="20"-->
<#--                         height="20"-->
<#--                         viewBox="0 0 24 24"-->
<#--                         fill="none"-->
<#--                         stroke="currentColor"-->
<#--                         stroke-width="2"-->
<#--                         stroke-linecap="round"-->
<#--                         stroke-linejoin="round"-->
<#--                         aria-hidden="true">-->

<#--                        <circle cx="12" cy="8" r="5"/>-->
<#--                        <path d="M8 12l-2 9 6-3 6 3-2-9"/>-->

<#--                    </svg>-->

<#--                    ${t("cabinet.menu.certificates")}-->

<#--                </a>-->

<#--                <a href="/cabinet/materials" <#if active == "materials">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M14 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"/><path d="M14 3v6h6"/><path d="M12 12v6M9 15l3 3 3-3"/></svg>-->
<#--                    ${t("cabinet.menu.materials")}-->
<#--                </a>-->

<#--                <a href="/cabinet/orders" <#if active == "orders">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 7h14l-1 13H6z"/><path d="M9 7a3 3 0 0 1 6 0"/></svg>-->
<#--                    ${t("cabinet.menu.orders")}-->
<#--                </a>-->
<#--                <a href="/cabinet/practices" <#if active == "practices">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9 4h6v3H9z"/><path d="M7 5H5v15h14V5h-2"/><path d="M9 13l2 2 4-4"/></svg>-->
<#--                    ${t("cabinet.menu.practices")}-->
<#--                    <#if (unviewedFeedbackCount!0) gt 0>-->
<#--                        <span class="cab-badge" data-feedback-badge>${unviewedFeedbackCount}</span>-->
<#--                    </#if>-->
<#--                </a>-->
<#--                <a href="/cabinet/rituals" <#if active == "rituals">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>-->
<#--                    ${t("cabinet.menu.rituals")}-->
<#--                </a>-->
<#--                <a href="/cabinet/state" <#if active == "state">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>-->
<#--                    ${t("cabinet.menu.state")}-->
<#--                </a>-->
<#--                <a href="/cabinet/trainings" <#if active == "trainings">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>-->
<#--                    ${t("cabinet.menu.trainings")}-->
<#--                </a>-->
<#--                <a href="/cabinet/messages" <#if active == "messages">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 5h16v11H9l-5 4z"/></svg>-->
<#--                    ${t("cabinet.menu.messages")}-->
<#--                </a>-->
<#--                <a href="/cabinet/profile" <#if active == "profile">class="is-active" aria-current="page"</#if>>-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="8" r="4"/><path d="M4 21c1-4 4-6 8-6s7 2 8 6"/></svg>-->
<#--                    ${t("cabinet.menu.profile")}-->
<#--                </a>-->
<#--            </nav>-->

<#--            <@langSwitch/>-->

<#--            <form class="cab-side__logout" method="post" action="/logout">-->
<#--                <#if _csrf??>-->
<#--                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>-->
<#--                </#if>-->
<#--                <button type="submit" class="cab-side__exit">-->
<#--                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M15 4h4v16h-4"/><path d="M10 8l-4 4 4 4M6 12h11"/></svg>-->
<#--                    ${t("cabinet.menu.logout")}-->
<#--                </button>-->
<#--            </form>-->
<#--        </aside>-->

<#--        <label for="cab-toggle" class="cab-overlay" aria-hidden="true"></label>-->

<#--        <main class="cab-main">-->
<#--            <div class="cab-top">-->
<#--                <label for="cab-toggle" class="cab-burger" aria-label="${t("cabinet.menu.burger")}">-->
<#--                    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M4 7h16M4 12h16M4 17h16"/></svg>-->
<#--                </label>-->
<#--                <h1>${title}</h1>-->
<#--            </div>-->

<#--            <#nested>-->
<#--        </main>-->
<#--    </div>-->
<#--    </body>-->
<#--    </html>-->
<#--</#macro>-->



<#-- Текст из messages/cabinet_*.properties на языке пользователя:
     ${c.t("cabinet.menu.home")}, с параметрами — ${c.t("cabinet.home.module", 1, 5)} -->
<#function t code args...>
    <#if args?has_content>
        <#return springMacroRequestContext.getMessage(code, args)>
    </#if>
    <#return springMacroRequestContext.getMessage(code)>
</#function>

<#function lang>
    <#return springMacroRequestContext.locale.language>
</#function>

<#macro langSwitch>
    <nav class="cab-lang" aria-label="${t("cabinet.lang.aria")}">
        <#list {"ru": "Русский", "ky": "Кыргызча", "en": "English"} as code, name>
            <a href="?lang=${code}" lang="${code}" title="${name}"
               class="cab-lang__item<#if lang() == code> is-active</#if>"<#if lang() == code> aria-current="true"</#if>>${code?upper_case}</a>
        </#list>
    </nav>
</#macro>

<#macro cabinet title="" active="" css="" redesign=false>
    <#if redesign>
        <!DOCTYPE html>
        <html lang="${lang()}">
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
            <link href="/css/redesign/cabinet.css" rel="stylesheet">
            <#if css?has_content>
                <link rel="stylesheet" href="/css/${css}">
            </#if>
        </head>
        <body class="cab-body">
        <div class="cab">
            <aside class="cab-side offcanvas-lg offcanvas-start" tabindex="-1" id="cabMenu" aria-label="${t('cabinet.menu.aria')}">
                <div class="offcanvas-body">
                    <div class="d-flex align-items-center justify-content-between mb-4">
                        <a href="/" class="cab-logo mb-0" aria-label="${t('cabinet.logo.aria')}">
                            <svg width="34" height="29" viewBox="0 0 48 40" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M22 30H14C7 30 3 25 5 19C2 14 6 8 12 9C13 4 19 2 23 5C26 2 32 2 35 5C40 4 45 9 43 14C46 18 44 24 39 25C38 29 33 31 29 29"/>
                                <path d="M12 9C13 13 17 15 20 13"/>
                                <path d="M23 5C22 9 25 12 28 11"/>
                                <path d="M35 5C34 9 37 12 40 13"/>
                                <path d="M5 19C9 18 12 20 13 24"/>
                                <path d="M19 19C23 16 28 20 33 17"/>
                                <path d="M29 29C27 26 24 26 22 30C21 33 22 36 24 38"/>
                                <path d="M25 33C28 29 33 29 36 31C33 35 28 35 25 33Z" fill="currentColor"/>
                            </svg>
                            <span>Brain Ecology</span>
                        </a>
                        <button type="button" class="btn-close d-lg-none" data-bs-dismiss="offcanvas" data-bs-target="#cabMenu" aria-label="${t('cabinet.menu.close')}"></button>
                    </div>

                    <nav class="cab-nav" aria-label="${t('cabinet.menu.aria')}">
                        <div class="cab-nav__group">${t('cabinet.menu.group.learning')}</div>
                        <a href="/cabinet"<#if active == "home"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-house"></i> ${t("cabinet.menu.home")}
                        </a>
                        <a href="/cabinet/courses"<#if active == "courses"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-journal-bookmark"></i> ${t("cabinet.menu.courses")}
                        </a>
                        <a href="/cabinet/progress"<#if active == "progress"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-graph-up-arrow"></i> ${t("cabinet.menu.progress")}
                        </a>
                        <a href="/cabinet/practices"<#if active == "practices"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-clipboard-check"></i> ${t("cabinet.menu.practices")}
                            <#if (unviewedFeedbackCount!0) gt 0>
                                <span class="count-badge" data-feedback-badge>${unviewedFeedbackCount}</span>
                            </#if>
                        </a>
                        <a href="/cabinet/materials"<#if active == "materials"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-file-earmark-arrow-down"></i> ${t("cabinet.menu.materials")}
                        </a>
                        <a href="/cabinet/certificates"<#if active == "certificates"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-award"></i> ${t("cabinet.menu.certificates")}
                        </a>

                        <div class="cab-nav__group">${t('cabinet.menu.group.practice')}</div>
                        <a href="/cabinet/rituals"<#if active == "rituals"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-clock-history"></i> ${t("cabinet.menu.rituals")}
                        </a>
                        <a href="/cabinet/state"<#if active == "state"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-heart-pulse"></i> ${t("cabinet.menu.state")}
                        </a>
                        <a href="/cabinet/trainings"<#if active == "trainings"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-grid-3x3"></i> ${t("cabinet.menu.trainings")}
                        </a>

                        <div class="cab-nav__group">${t('cabinet.menu.group.account')}</div>
                        <a href="/cabinet/messages"<#if active == "messages"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-chat-dots"></i> ${t("cabinet.menu.messages")}
                        </a>
                        <a href="/cabinet/orders"<#if active == "orders"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-bag"></i> ${t("cabinet.menu.orders")}
                        </a>
                        <a href="/cabinet/profile"<#if active == "profile"> class="is-active" aria-current="page"</#if>>
                            <i class="bi bi-person"></i> ${t("cabinet.menu.profile")}
                        </a>
                    </nav>

                    <div class="cab-side__bottom">
                        <nav class="lang-switch" aria-label="${t("cabinet.lang.aria")}">
                            <#list {"ky": "Кыргызча", "ru": "Русский", "en": "English"} as code, name>
                                <a href="?lang=${code}" data-lang="${code}" lang="${code}" title="${name}"
                                   class="<#if lang() == code>active</#if>"<#if lang() == code> aria-current="true"</#if>>${(code == "ky")?then("КЫР", (code == "ru")?then("РУС", "ENG"))}</a>
                            </#list>
                        </nav>

                        <#if currentUser??>
                            <#assign fInitial = (currentUser.firstName?has_content)?then(currentUser.firstName?substring(0, 1)?upper_case, "")>
                            <#assign lInitial = (currentUser.lastName?has_content)?then(currentUser.lastName?substring(0, 1)?upper_case, "")>
                            <#assign initials = (fInitial + lInitial)>
                            <#if !initials?has_content>
                                <#assign initials = (currentUser.email?has_content)?then(currentUser.email?substring(0, 1)?upper_case, "U")>
                            </#if>
                            <#assign userName = (currentUser.firstName!"" + " " + currentUser.lastName!"")?trim>
                            <#if !userName?has_content><#assign userName = currentUser.email></#if>
                            <#assign userEmail = currentUser.email>
                        <#else>
                            <#assign initials = "U">
                            <#assign userName = "User">
                            <#assign userEmail = "">
                        </#if>

                        <div class="cab-user">
                            <span class="avatar">${initials}</span>
                            <div class="min-w-0"><b>${userName}</b><small>${userEmail}</small></div>
                            <form method="post" action="/logout" class="ms-auto">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <button type="submit" class="link-btn" aria-label="${t("cabinet.menu.logout")}" data-bs-toggle="tooltip" data-bs-title="${t("cabinet.menu.logout")}">
                                    <i class="bi bi-box-arrow-right"></i>
                                </button>
                            </form>
                        </div>
                    </div>
                </div>
            </aside>

            <main class="cab-main">
                <div class="cab-top">
                    <button class="cab-burger d-lg-none" type="button" data-bs-toggle="offcanvas" data-bs-target="#cabMenu" aria-controls="cabMenu" aria-label="${t('cabinet.menu.burger')}">
                        <i class="bi bi-list"></i>
                    </button>
                    <h1>${title}</h1>
                    <div class="cab-top__actions">
                        <a href="/courses" class="cab-top__link">
                            <i class="bi bi-grid"></i> <span>${t("cabinet.top.catalog")}</span>
                        </a>
                    </div>
                </div>
                <div class="cab-content">
                    <#nested>
                </div>
            </main>
        </div>

        <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js" integrity="sha384-YvpcrYf0tY3lHB60NNkmXc5s9fDVZLESaAA55NDzOxhy9GkcIdslK1eN7N6jIeHz" crossorigin="anonymous"></script>
        <script src="/js/redesign/common.js"></script>
        <script src="/js/redesign/cabinet.js"></script>
        </body>
        </html>
    <#else>
        <!DOCTYPE html>
        <html lang="${lang()}">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>${title} · Brain Ecology</title>
            <link rel="stylesheet" href="/css/style.css">
            <link rel="stylesheet" href="/css/practices.css">
            <#if css?has_content>
                <link rel="stylesheet" href="/css/${css}">
            </#if>
        </head>
        <body>
        <div class="cab">
            <input type="checkbox" id="cab-toggle" class="cab-toggle">

            <aside class="cab-side" id="cab-menu">
                <a class="logo" href="/" aria-label="${t("cabinet.logo.aria")}">
                    <svg width="40" height="34" viewBox="0 0 48 40" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 30H14C7 30 3 25 5 19C2 14 6 8 12 9C13 4 19 2 23 5C26 2 32 2 35 5C40 4 45 9 43 14C46 18 44 24 39 25C38 29 33 31 29 29"/><path d="M12 9C13 13 17 15 20 13"/><path d="M23 5C22 9 25 12 28 11"/><path d="M35 5C34 9 37 12 40 13"/><path d="M5 19C9 18 12 20 13 24"/><path d="M19 19C23 16 28 20 33 17"/><path d="M29 29C27 26 24 26 22 30C21 33 22 36 24 38"/><path d="M25 33C28 29 33 29 36 31C33 35 28 35 25 33Z" fill="currentColor"/></svg>
                    <span class="logo__text"><span class="logo__brain">Brain</span><span class="logo__ecology">Ecology</span></span>
                </a>

                <nav class="cab-nav" aria-label="${t("cabinet.menu.aria")}">
                    <a href="/cabinet" <#if active == "home">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 11l8-7 8 7v9h-5v-6H9v6H4z"/></svg>
                        ${t("cabinet.menu.home")}
                    </a>
                    <a href="/cabinet/courses" <#if active == "courses">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 5h6a3 3 0 0 1 3 3v12a2 2 0 0 0-2-2H4z"/><path d="M20 5h-5a2 2 0 0 0-2 2"/><path d="M13 20a2 2 0 0 1 2-2h5V5"/></svg>
                        ${t("cabinet.menu.courses")}
                    </a>
                    <a href="/cabinet/progress" <#if active == "progress">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/></svg>
                        ${t("cabinet.menu.progress")}
                    </a>

                    <a href="/cabinet/certificates"
                       <#if active == "certificates">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <circle cx="12" cy="8" r="5"/>
                            <path d="M8 12l-2 9 6-3 6 3-2-9"/>
                        </svg>
                        ${t("cabinet.menu.certificates")}
                    </a>

                    <a href="/cabinet/materials" <#if active == "materials">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M14 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"/><path d="M14 3v6h6"/><path d="M12 12v6M9 15l3 3 3-3"/></svg>
                        ${t("cabinet.menu.materials")}
                    </a>

                    <a href="/cabinet/orders" <#if active == "orders">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 7h14l-1 13H6z"/><path d="M9 7a3 3 0 0 1 6 0"/></svg>
                        ${t("cabinet.menu.orders")}
                    </a>
                    <a href="/cabinet/practices" <#if active == "practices">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9 4h6v3H9z"/><path d="M7 5H5v15h14V5h-2"/><path d="M9 13l2 2 4-4"/></svg>
                        ${t("cabinet.menu.practices")}
                        <#if (unviewedFeedbackCount!0) gt 0>
                            <span class="cab-badge" data-feedback-badge>${unviewedFeedbackCount}</span>
                        </#if>
                    </a>
                    <a href="/cabinet/rituals" <#if active == "rituals">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                        ${t("cabinet.menu.rituals")}
                    </a>
                    <a href="/cabinet/state" <#if active == "state">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
                        ${t("cabinet.menu.state")}
                    </a>
                    <a href="/cabinet/trainings" <#if active == "trainings">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
                        ${t("cabinet.menu.trainings")}
                    </a>
                    <a href="/cabinet/messages" <#if active == "messages">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 5h16v11H9l-5 4z"/></svg>
                        ${t("cabinet.menu.messages")}
                    </a>
                    <a href="/cabinet/profile" <#if active == "profile">class="is-active" aria-current="page"</#if>>
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="8" r="4"/><path d="M4 21c1-4 4-6 8-6s7 2 8 6"/></svg>
                        ${t("cabinet.menu.profile")}
                    </a>
                </nav>

                <@langSwitch/>

                <form class="cab-side__logout" method="post" action="/logout">
                    <#if _csrf??>
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                    </#if>
                    <button type="submit" class="cab-side__exit">
                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M15 4h4v16h-4"/><path d="M10 8l-4 4 4 4M6 12h11"/></svg>
                        ${t("cabinet.menu.logout")}
                    </button>
                </form>
            </aside>

            <label for="cab-toggle" class="cab-overlay" aria-hidden="true"></label>

            <main class="cab-main">
                <div class="cab-top">
                    <label for="cab-toggle" class="cab-burger" aria-label="${t("cabinet.menu.burger")}">
                        <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M4 7h16M4 12h16M4 17h16"/></svg>
                    </label>
                    <h1>${title}</h1>
                </div>

                <#nested>
            </main>
        </div>
        </body>
        </html>
    </#if>
</#macro>
