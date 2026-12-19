<#import "/spring.ftl" as spring>
<#import "macros/i18n.ftlh" as i>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>
<#import "macros/pagination.ftlh" as pg>

<#assign pageTitle><@spring.message "catalog.page.title"/></#assign>

<#assign currentDirection = direction!"">
<#assign currentQuery = query!"">
<#assign currentSort = sort!"order">
<#assign queryExtra = (currentQuery == "")?then("", "q=" + currentQuery?url + "&")>
<#assign sortExtra = (currentSort == "order")?then("", "sort=" + currentSort + "&")>
<#assign directionExtra = (currentDirection == "")?then("", "direction=" + currentDirection + "&")>
<#assign pageExtra = directionExtra + queryExtra + sortExtra>

<@l.main title=pageTitle redesign=true
         styles=["/css/redesign/public.css", "/css/redesign/catalog.css"]
         scripts=["/js/redesign/catalog.js"]>

    <header class="page-head">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-end">
                <div class="col-lg-6">
                    <nav aria-label="<@spring.message "course.crumbs.courses"/>">
                        <ol class="breadcrumb mb-0">
                            <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                            <li class="breadcrumb-item active" aria-current="page"><@spring.message "course.crumbs.courses"/></li>
                        </ol>
                    </nav>
                    <h1 class="hero__title-anim"><@spring.message "catalog.page.title"/></h1>
                    <p class="page-head__lead"><@spring.message "catalog.page.lead"/></p>
                    <div class="page-head__facts">
                        <span><i class="bi bi-laptop"></i> <@spring.message "course.hero.online"/></span>
                        <#if accessDays??>
                            <span><i class="bi bi-calendar-check"></i> <@spring.message "course.facts.access"/> ${accessDays?c} <@spring.message "course.buy.days"/></span>
                        </#if>
                        <span><i class="bi bi-person-check"></i> <@spring.message "home.programs.curator"/></span>
                    </div>
                </div>
                <div class="col-lg-6">
                    <form class="search-box glass" role="search" action="/courses" method="get">
                        <i class="bi bi-search"></i>
                        <label for="searchInput" class="visually-hidden"><@spring.message "catalog.search.label"/></label>
                        <input type="search" class="form-control" id="searchInput" name="q" value="${currentQuery}" maxlength="100"
                               placeholder="<@spring.message "catalog.search.placeholder"/>" autocomplete="off">
                        <#if currentDirection != ""><input type="hidden" name="direction" value="${currentDirection}"></#if>
                        <#if currentSort != "order"><input type="hidden" name="sort" value="${currentSort}"></#if>
                    </form>
                </div>
            </div>
        </div>
    </header>

    <div class="toolbar">
        <div class="container d-flex flex-wrap align-items-center gap-2 gap-md-3">
            <nav class="dir-filter me-auto" aria-label="<@spring.message "catalog.directions.label"/>">
                <a href="/courses<#if queryExtra + sortExtra != "">?${(queryExtra + sortExtra)?keep_before_last("&")}</#if>" class="dir-filter__link<#if currentDirection == ""> is-active</#if>"<#if currentDirection == ""> aria-current="page"</#if>>
                    <@spring.message "catalog.directions.all"/>
                </a>
                <#list directions![] as item>
                    <a href="/courses?${queryExtra}${sortExtra}direction=${item.code()}" class="dir-filter__link<#if currentDirection == item.code()> is-active</#if>"<#if currentDirection == item.code()> aria-current="page"</#if>>
                        ${i.textOr("home.directions." + item.code() + ".title", item.title())}
                    </a>
                </#list>
            </nav>
            <span class="toolbar__count"><@spring.message "catalog.total"/> <b>${page.totalElements?c}</b></span>
            <form class="d-flex" action="/courses" method="get" data-sort-form>
                <#if currentDirection != ""><input type="hidden" name="direction" value="${currentDirection}"></#if>
                <#if currentQuery != ""><input type="hidden" name="q" value="${currentQuery}"></#if>
                <label for="sortSelect" class="visually-hidden"><@spring.message "catalog.sort.label"/></label>
                <select class="form-select w-auto" id="sortSelect" name="sort">
                    <#list sorts![] as option>
                        <option value="${option}"<#if option == currentSort> selected</#if>><@spring.message "catalog.sort." + option/></option>
                    </#list>
                </select>
                <noscript><button type="submit" class="btn btn-sm btn-primary ms-2"><@spring.message "catalog.sort.label"/></button></noscript>
            </form>
            <#assign gridTitle><@spring.message "catalog.view.grid"/></#assign>
            <#assign listTitle><@spring.message "catalog.view.list"/></#assign>
            <div class="view-toggle d-none d-md-inline-flex" role="group" aria-label="<@spring.message "catalog.view.label"/>">
                <button type="button" class="active" data-view="grid" aria-label="${gridTitle}" data-bs-toggle="tooltip" data-bs-title="${gridTitle}"><i class="bi bi-grid"></i></button>
                <button type="button" data-view="list" aria-label="${listTitle}" data-bs-toggle="tooltip" data-bs-title="${listTitle}"><i class="bi bi-list-ul"></i></button>
            </div>
        </div>
    </div>

    <section class="section pt-5">
        <div class="container">

            <#if page.content?has_content>

                <div class="row g-4 catalog-grid" id="catalogGrid">
                    <#list page.content as course>
                        <#assign activeModules = course.modules?filter(m -> m.isActive)>
                        <#assign title = cardTitles[course.id?c]!course.title>
                        <div class="col-lg-6 catalog-item" data-reveal style="--d:.${course?counter}s">
                            <article class="course-card" data-tilt id="course-${course.id?c}">
                                <div class="course-card__glow"></div>
                                <div class="course-card__cover<#if course?is_even_item> course-card__cover--alt</#if><#if course.coverUrl?has_content> course-card__cover--img</#if>">
                                    <div class="course-card__cover-badges">
                                        <#if (course.sortOrder!0) gt 0><span><@spring.message "course.hero.course"/> ${course.sortOrder}</span></#if>
                                        <span><@spring.message "course.hero.online"/></span>
                                    </div>
                                    <#if course.coverUrl?has_content>
                                        <img src="${course.coverUrl}" alt="${title}" loading="lazy">
                                    <#else>
                                        <i class="bi bi-journal-bookmark"></i>
                                    </#if>
                                </div>
                                <div class="course-card__body">
                                    <div class="d-flex flex-wrap gap-2">
                                        <#if (course.category.code)??>
                                            <span class="tag tag--blue"><i class="bi bi-bookmark"></i> ${i.textOr("home.directions." + course.category.code + ".title", course.category.title)}</span>
                                        </#if>
                                        <span class="tag"><i class="bi bi-collection"></i> ${f.modulesLabel(activeModules?size)}</span>
                                        <span class="tag"><i class="bi bi-person-check"></i> <@spring.message "home.programs.curator"/></span>
                                    </div>
                                    <h3>${title}</h3>
                                    <p class="text-secondary mb-0">${cardTexts[course.id?c]!""}</p>

                                    <div class="course-card__inside">
                                        <small><@spring.message "course.program.inEveryModule"/>:</small>
                                        <#assign inside = [
                                            {"icon": "bi-book", "key": "course.program.theory"},
                                            {"icon": "bi-person-arms-up", "key": "course.program.practices"},
                                            {"icon": "bi-arrow-repeat", "key": "course.program.rituals"},
                                            {"icon": "bi-puzzle", "key": "course.program.training"},
                                            {"icon": "bi-clipboard2-pulse", "key": "course.program.diagnostics"},
                                            {"icon": "bi-folder2-open", "key": "course.program.materials"}
                                        ]>
                                        <#list inside as part>
                                            <#assign partTitle><@spring.message part.key/></#assign>
                                            <i class="bi ${part.icon}" data-bs-toggle="tooltip" data-bs-title="${partTitle}" aria-label="${partTitle}"></i>
                                        </#list>
                                    </div>

                                    <#if activeModules?has_content>
                                        <button class="program-toggle" type="button" data-bs-toggle="collapse" data-bs-target="#program-${course.id?c}"
                                                aria-expanded="false" aria-controls="program-${course.id?c}">
                                            <@spring.message "catalog.card.program"/> <i class="bi bi-chevron-down"></i>
                                        </button>
                                        <div class="collapse" id="program-${course.id?c}">
                                            <ol class="program-list">
                                                <#list activeModules as module>
                                                    <li>${module.title}</li>
                                                </#list>
                                            </ol>
                                        </div>
                                    </#if>
                                </div>
                                <#if activeModules?has_content>
                                    <div class="module-dots" aria-hidden="true">
                                        <#list 1..[activeModules?size, 12]?min as dot><span style="--i:${dot}"></span></#list>
                                    </div>
                                </#if>
                                <div class="course-card__foot">
                                    <div class="course-card__price">
                                        <small><@spring.message "course.buy.price"/></small>${f.money(course.price, course.currency)}
                                        <#if course.accessDurationDays??>
                                            <span class="course-card__access">
                                                <i class="bi bi-clock"></i>
                                                <@spring.message "course.buy.access"/> ${course.accessDurationDays?c} <@spring.message "course.buy.days"/>
                                            </span>
                                        </#if>
                                    </div>
                                    <a href="/courses/${course.id?c}" class="btn btn-primary">
                                        <@spring.message "catalog.card.details"/> <i class="bi bi-arrow-up-right ms-1"></i>
                                    </a>
                                </div>
                            </article>
                        </div>
                    </#list>
                </div>

                <div class="mt-5">
                    <@pg.bePager page=page url="/courses" extra=pageExtra/>
                </div>

            <#else>

                <div class="be-empty">
                    <div class="be-empty__icon"><i class="bi bi-journal-bookmark"></i></div>
                    <#if currentQuery != "">
                        <h2 class="h4"><@spring.message "catalog.search.empty"/></h2>
                        <a href="/courses" class="btn btn-outline-primary"><@spring.message "catalog.search.reset"/></a>
                    <#else>
                        <h2 class="h4"><@spring.message (currentDirection == "")?then("catalog.page.empty", "catalog.directions.empty")/></h2>
                        <#if currentDirection != "">
                            <a href="/courses" class="btn btn-outline-primary"><@spring.message "catalog.directions.all"/></a>
                        </#if>
                    </#if>
                </div>

            </#if>

            <section class="cta-strip mt-5" data-reveal="zoom">
                <div class="d-flex flex-column flex-md-row align-items-md-center gap-3 gap-md-4">
                    <div class="cta-strip__icon"><i class="bi bi-building"></i></div>
                    <div class="flex-grow-1">
                        <h2 class="h3 mb-1"><@spring.message "catalog.cta.title"/></h2>
                        <p class="mb-0 opacity-75"><@spring.message "catalog.cta.text"/></p>
                    </div>
                    <a href="/corporate" class="btn btn-light text-primary flex-shrink-0">
                        <@spring.message "home.corporate.button"/> <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </div>
            </section>

        </div>
    </section>

</@l.main>
