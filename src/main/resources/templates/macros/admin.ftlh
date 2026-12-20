<#import "cabinet.ftlh" as c>

<#macro admin title="" active="" pageTitle="" subtitle="" crumbs=[] topActionUrl="" topActionLabel="" topActionIcon="" topActionBlank=false secondaryActionUrl="" secondaryActionLabel="" secondaryActionIcon="" secondaryActionBlank=false css=[] js=[] hasConfirmModal=false hasRichEditor=false>
    <#local path = currentPath!"">
    <#local resolvedTitle = pageTitle?has_content?then(pageTitle, title)>
    <#local isCoursesActive = active == "courses"
    || path?starts_with("/admin/courses")
    || path?starts_with("/admin/modules")
    || path?starts_with("/admin/items")>

    <!DOCTYPE html>
    <html lang="${c.lang()}">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <#if _csrf??>
            <meta name="_csrf" content="${_csrf.token}">
            <meta name="_csrf_header" content="${_csrf.headerName}">
        </#if>
        <title>${title} · ${c.t("admin.dashboard.pageTitle")} · Brain Ecology</title>

        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&display=swap" rel="stylesheet">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
        <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet" integrity="sha384-XGjxtQfXaH2tnPFa9x+ruJTuLE3Aa6LhHSWRr1XeTyhezb4abCG4ccI5AkVDxqC+" crossorigin="anonymous">
        <link href="/css/redesign/site.css" rel="stylesheet">
        <link href="/css/redesign/cabinet.css" rel="stylesheet">
        <link href="/css/redesign/admin.css" rel="stylesheet">
        <#list css as cssFile>
            <link href="/css/${cssFile}" rel="stylesheet">
        </#list>
    </head>
    <body class="cab-body">

    <div class="cab">
        <aside class="cab-side offcanvas-lg offcanvas-start" tabindex="-1" id="admMenu" aria-label="${c.t("admin.menu.aria")}">
            <div class="offcanvas-body">
                <div class="d-flex align-items-start justify-content-between mb-4">
                    <a href="/" class="cab-logo mb-0" aria-label="${c.t("cabinet.logo.aria")}">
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
                        <span>Brain Ecology<small>${c.t("admin.eyebrow")}</small></span>
                    </a>
                    <button type="button" class="btn-close d-lg-none" data-bs-dismiss="offcanvas" data-bs-target="#admMenu" aria-label="${c.t("cabinet.menu.close")}"></button>
                </div>

                <nav class="cab-nav" aria-label="${c.t("admin.menu.aria")}">
                    <div class="cab-nav__group">${c.t("admin.menu.group.school")}</div>
                    <a href="/admin"<#if active == "dashboard" || path == "/admin" || path == "/admin/"> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-speedometer2"></i> ${c.t("admin.menu.dashboard")}
                    </a>
                    <a href="/admin/courses"<#if isCoursesActive> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-journal-bookmark"></i> ${c.t("admin.menu.courses")}
                    </a>
                    <a href="/admin/products"<#if active == "products" || path?starts_with("/admin/products")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-box-seam"></i> ${c.t("admin.menu.products")}
                    </a>
                    <a href="/admin/articles"<#if active == "articles" || path?starts_with("/admin/articles")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-file-earmark-richtext"></i> ${c.t("admin.menu.articles")}
                    </a>
                    <a href="/admin/users"<#if active == "users" || path?starts_with("/admin/users")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-people"></i> ${c.t("admin.menu.users")}
                    </a>
                    <a href="/admin/enrollments"<#if active == "enrollments" || path?starts_with("/admin/enrollments")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-key"></i> ${c.t("admin.menu.enrollments")}
                    </a>

                    <div class="cab-nav__group">${c.t("admin.menu.group.sales")}</div>
                    <a href="/admin/orders"<#if active == "orders" || path?starts_with("/admin/orders")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-bag"></i> ${c.t("admin.menu.orders")}
                        <#if (adminPendingOrdersCount!0) gt 0>
                            <span class="count-badge">${adminPendingOrdersCount?c}</span>
                        </#if>
                    </a>
                    <a href="/admin/refund-requests"<#if active == "refunds" || path?starts_with("/admin/refund-requests")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-arrow-counterclockwise"></i> ${c.t("admin.menu.refundRequests")}
                    </a>
                    <a href="/admin/stats/revenue"<#if active == "revenue" || path?starts_with("/admin/stats/revenue")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-graph-up"></i> ${c.t("admin.menu.revenue")}
                    </a>
                    <a href="/admin/feedback"<#if active == "feedback" || path?starts_with("/admin/feedback")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-envelope"></i> ${c.t("admin.menu.feedback")}
                    </a>
                    <a href="/admin/corporate-requests"<#if active == "corporate" || path?starts_with("/admin/corporate-requests")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-building"></i> ${c.t("admin.menu.corporate")}
                        <#if (adminNewCorporateCount!0) gt 0>
                            <span class="count-badge">${adminNewCorporateCount?c}</span>
                        </#if>
                    </a>
                    <a href="/admin/corporate-clients"<#if active == "corporateClients" || path?starts_with("/admin/corporate-clients")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-people"></i> ${c.t("admin.menu.corporateClients")}
                    </a>
                    <a href="/admin/pages"<#if active == "pages" || path?starts_with("/admin/pages")> class="is-active" aria-current="page"</#if>>
                        <i class="bi bi-file-earmark-richtext"></i> ${c.t("admin.menu.pages")}
                    </a>

                    <div class="cab-nav__group">${c.t("admin.menu.group.links")}</div>
                    <a href="/curator">
                        <i class="bi bi-person-workspace"></i> ${c.t("nav.curator")}
                    </a>
                    <a href="/curator/telegram">
                        <i class="bi bi-telegram"></i> ${c.t("telegram.panel.title")}
                    </a>
                    <a href="/">
                        <i class="bi bi-box-arrow-up-left"></i> ${c.t("admin.menu.toSiteShort")}
                    </a>
                </nav>

                <div class="cab-side__bottom">
                    <nav class="lang-switch" aria-label="${c.t("cabinet.lang.aria")}">
                        <#list {"ky": "Кыргызча", "ru": "Русский", "en": "English"} as code, name>
                            <a href="?lang=${code}" data-lang="${code}" lang="${code}" title="${name}"
                               class="<#if c.lang() == code>active</#if>"<#if c.lang() == code> aria-current="true"</#if>>${(code == "ky")?then("КЫР", (code == "ru")?then("РУС", "ENG"))}</a>
                        </#list>
                    </nav>

                    <#if currentUser??>
                        <#assign fInitial = (currentUser.firstName?has_content)?then(currentUser.firstName?substring(0, 1)?upper_case, "")>
                        <#assign lInitial = (currentUser.lastName?has_content)?then(currentUser.lastName?substring(0, 1)?upper_case, "")>
                        <#assign initials = (fInitial + lInitial)>
                        <#if !initials?has_content>
                            <#assign initials = (currentUser.email?has_content)?then(currentUser.email?substring(0, 1)?upper_case, "A")>
                        </#if>
                        <#assign userName = (currentUser.firstName!"" + " " + currentUser.lastName!"")?trim>
                        <#if !userName?has_content><#assign userName = currentUser.email></#if>
                        <#assign userEmail = currentUser.email>
                    <#else>
                        <#assign initials = (c.lang() == "en")?then("AD", "АД")>
                        <#assign userName = c.t("admin.role.ADMIN")>
                        <#assign userEmail = "">
                    </#if>

                    <div class="cab-user">
                        <span class="avatar avatar--dark">${initials}</span>
                        <div class="min-w-0"><b>${userName}</b><#if userEmail?has_content><small>${userEmail}</small></#if></div>
                        <form method="post" action="/logout" class="ms-auto">
                            <#if _csrf??>
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            </#if>
                            <button type="submit" class="link-btn" aria-label="${c.t("cabinet.menu.logout")}" data-bs-toggle="tooltip" data-bs-title="${c.t("cabinet.menu.logout")}">
                                <i class="bi bi-box-arrow-right"></i>
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </aside>

        <main class="cab-main">
            <div class="cab-top">
                <button class="cab-burger d-lg-none" type="button" data-bs-toggle="offcanvas" data-bs-target="#admMenu" aria-controls="admMenu" aria-label="${c.t("admin.menu.aria")}">
                    <i class="bi bi-list"></i>
                </button>
                <div class="min-w-0">
                    <#if crumbs?has_content>
                        <nav aria-label="Breadcrumb">
                            <ol class="breadcrumb adm-crumbs mb-1">
                                <#list crumbs as crumb>
                                    <#if crumb?is_last>
                                        <li class="breadcrumb-item active" aria-current="page">${crumb.label}</li>
                                    <#else>
                                        <li class="breadcrumb-item"><a href="${crumb.url}">${crumb.label}</a></li>
                                    </#if>
                                </#list>
                            </ol>
                        </nav>
                    <#else>
                        <span class="eyebrow mb-1">${c.t("admin.eyebrow")}</span>
                    </#if>
                    <h1 class="text-truncate">${resolvedTitle}</h1>
                    <#if subtitle?has_content>
                        <p class="text-secondary mb-0 small fw-semibold">${subtitle}</p>
                    </#if>
                </div>
                <div class="cab-top__actions">
                    <#if secondaryActionUrl?has_content && secondaryActionLabel?has_content>
                        <a href="${secondaryActionUrl}" class="btn btn-outline-primary"<#if secondaryActionBlank> target="_blank" rel="noopener"</#if>>
                            <#if secondaryActionIcon?has_content><i class="bi ${secondaryActionIcon} me-1"></i></#if>${secondaryActionLabel}
                        </a>
                    </#if>
                    <#if topActionUrl?has_content && topActionLabel?has_content>
                        <a href="${topActionUrl}" class="btn btn-primary"<#if topActionBlank> target="_blank" rel="noopener"</#if>>
                            <#if topActionIcon?has_content><i class="bi ${topActionIcon} me-1"></i></#if>${topActionLabel}
                        </a>
                    </#if>
                </div>
            </div>

            <div class="cab-content">
                <#nested>
            </div>
        </main>
    </div>

    <#if hasConfirmModal>
        <div class="modal fade" id="confirmModal" tabindex="-1" aria-labelledby="confirmTitle" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content">
                    <div class="modal-header">
                        <h3 class="modal-title h5" id="confirmTitle">${c.t("admin.confirm.title")}</h3>
                        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="${c.t("cabinet.menu.close")}"></button>
                    </div>
                    <div class="modal-body text-secondary" id="confirmText"></div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-outline-primary" data-bs-dismiss="modal">${c.t("admin.cancel")}</button>
                        <button type="button" class="btn btn-danger" id="confirmOk">${c.t("admin.confirm.ok")}</button>
                    </div>
                </div>
            </div>
        </div>
    </#if>

    <script src="/js/vendor/bootstrap/bootstrap.bundle.min.js"></script>
    <script src="/js/redesign/common.js"></script>
    <script src="/js/redesign/admin.js"></script>
    <#if hasRichEditor>
        <script src="/js/vendor/tinymce/tinymce.min.js"></script>
        <script src="/js/redesign/rich-editor.js" defer></script>
    </#if>
    <#list js as jsFile>
        <script src="/js/${jsFile}" defer></script>
    </#list>
    </body>
    </html>
</#macro>