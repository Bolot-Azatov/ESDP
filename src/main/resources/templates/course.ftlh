<#import "/spring.ftl" as spring>
<#import "macros/i18n.ftlh" as i>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>
<#import "macros/payments.ftlh" as pay>

<#function lines value>
    <#local result = []>
    <#list (value!"")?split("\n") as line>
        <#if line?trim?has_content>
            <#local result = result + [line?trim]>
        </#if>
    </#list>
    <#return result>
</#function>

<#macro buyAction cls="btn btn-primary">
    <#if hasAccess>
        <a href="/cabinet" class="${cls}"><@spring.message "course.buy.startLearning"/></a>
    <#elseif currentUser?? && !((currentUser.isEmailVerified)!false)>
        <div class="small mb-2" role="status"><@spring.message "course.buy.verifyEmail"/></div>
        <a href="/verify-email" class="${cls}"><@spring.message "course.buy.verifyAction"/></a>
    <#elseif currentUser??>
        <form method="post" action="/courses/${course.id?c}/buy" class="m-0" data-single-submit>
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="submit" class="${cls}"><@spring.message "course.buy.buyCourse"/></button>
        </form>
    <#else>
        <a href="/courses/${course.id?c}/buy" class="${cls}"><@spring.message "course.buy.loginBuy"/></a>
    </#if>
</#macro>

<#assign audience = lines(text.audience!"")>
<#assign problems = lines(text.problems!"")>
<#assign results = lines(text.results!"")>
<#assign materials = lines(text.materialsInfo!"")>
<#assign hasAbout = audience?has_content || problems?has_content>
<#assign curatorHtml = curatorInfoHtml!"">
<#assign certificateHtml = certificateRulesHtml!"">
<#assign hasSupport = curatorHtml?has_content || certificateHtml?has_content>
<#assign price = f.money(course.price, course.currency)>

<@l.main title=text.title redesign=true
         styles=["/css/content.css", "/css/redesign/public.css", "/css/redesign/course.css"]
         scripts=["/js/redesign/course.js"]>

    <header class="page-head course-hero">
        <div class="container">
            <div class="row g-4 g-lg-5">
                <div class="col-lg-7">
                    <nav aria-label="<@spring.message "course.crumbs.courses"/>">
                        <ol class="breadcrumb mb-3">
                            <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                            <li class="breadcrumb-item"><a href="/courses"><@spring.message "course.crumbs.courses"/></a></li>
                            <li class="breadcrumb-item active text-truncate d-none d-sm-block" aria-current="page">${text.title}</li>
                        </ol>
                    </nav>
                    <div class="d-flex flex-wrap gap-2">
                        <#if (course.sortOrder!0) gt 0><span class="tag tag--blue"><@spring.message "course.hero.course"/> ${course.sortOrder}</span></#if>
                        <#if (course.category.code)??>
                            <span class="tag"><i class="bi bi-bookmark"></i> ${i.textOr("home.directions." + course.category.code + ".title", course.category.title)}</span>
                        </#if>
                        <span class="tag"><i class="bi bi-collection"></i> ${f.modulesLabel(structure.modules?size)}</span>
                        <span class="tag"><i class="bi bi-laptop"></i> <@spring.message "course.hero.online"/></span>
                    </div>
                    <h1>${text.title}</h1>
                    <#if descriptionHtml?has_content>
                        <div class="page-head__lead content" data-zoomable>${descriptionHtml?no_esc}</div>
                    </#if>
                    <div class="hero-facts">
                        <#if text.formatInfo?has_content>
                            <div class="hero-fact glass"><small><@spring.message "course.facts.format"/></small><b><i class="bi bi-laptop"></i>${text.formatInfo}</b></div>
                        </#if>
                        <#if text.durationInfo?has_content>
                            <div class="hero-fact glass"><small><@spring.message "course.facts.duration"/></small><b><i class="bi bi-hourglass-split"></i>${text.durationInfo}</b></div>
                        </#if>
                        <#if course.accessDurationDays??>
                            <div class="hero-fact glass"><small><@spring.message "course.facts.access"/></small><b><i class="bi bi-calendar-check"></i>${course.accessDurationDays?c} <@spring.message "course.buy.days"/></b></div>
                        </#if>
                    </div>
                </div>
                <div class="col-lg-5 buy-col">
                    <aside class="buy-card" id="buyCard" data-reveal="zoom">
                        <#if course.coverUrl?has_content>
                            <div class="buy-card__cover course-card__cover--img"><img src="${course.coverUrl}" alt="${text.title}"></div>
                        <#else>
                            <div class="buy-card__cover"><i class="bi bi-journal-bookmark"></i></div>
                        </#if>
                        <div class="buy-card__body">
                            <div class="d-flex justify-content-between align-items-end gap-3 mb-3">
                                <div>
                                    <div class="buy-card__label"><@spring.message "course.buy.price"/></div>
                                    <div class="buy-card__price">${price}</div>
                                </div>
                                <#if course.accessDurationDays??>
                                    <div class="buy-card__label text-end">
                                        <i class="bi bi-clock"></i> <@spring.message "course.buy.access"/> ${course.accessDurationDays?c} <@spring.message "course.buy.days"/>
                                    </div>
                                </#if>
                            </div>

                            <#if hasAccess>
                                <div class="access-badge"><i class="bi bi-check-circle-fill"></i> <@spring.message "course.buy.available"/></div>
                                <a href="/cabinet" class="btn btn-primary btn-lg w-100 mb-2">
                                    <@spring.message "course.buy.startLearning"/> <i class="bi bi-play-fill ms-1"></i>
                                </a>
                            <#elseif currentUser?? && !((currentUser.isEmailVerified)!false)>
                                <p class="small text-secondary mb-2" role="status"><@spring.message "course.buy.verifyEmail"/></p>
                                <a href="/verify-email" class="btn btn-outline-primary btn-lg w-100 mb-2">
                                    <@spring.message "course.buy.verifyAction"/> <i class="bi bi-envelope-check ms-1"></i>
                                </a>
                            <#elseif currentUser??>
                                <form method="post" action="/courses/${course.id?c}/buy" data-single-submit>
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="btn btn-primary btn-lg w-100 mb-2">
                                        <@spring.message "course.buy.buyCourse"/> <i class="bi bi-bag-check ms-1"></i>
                                    </button>
                                </form>
                            <#else>
                                <a href="/courses/${course.id?c}/buy" class="btn btn-primary btn-lg w-100 mb-2">
                                    <@spring.message "course.buy.loginBuy"/> <i class="bi bi-arrow-right ms-1"></i>
                                </a>
                                <p class="small text-secondary mb-2"><@spring.message "course.buy.loginHint"/></p>
                            </#if>

                            <#if !hasAccess>
                                <p class="small text-secondary mb-2"><@spring.message "course.buy.offerNote"/> <a href="/legal/offer"><@spring.message "course.buy.offerLink"/></a></p>
                            </#if>
                            <a href="#program" class="btn btn-outline-primary w-100"><@spring.message "course.buy.viewProgram"/></a>
                            <@pay.logos/>
                            <ul class="buy-card__perks">
                                <li><i class="bi bi-person-check"></i> <@spring.message "course.curator.title"/></li>
                                <#if certificateHtml?has_content>
                                    <li><i class="bi bi-award"></i> <@spring.message "course.certificate.title"/></li>
                                </#if>
                            </ul>
                        </div>
                    </aside>
                </div>
            </div>
        </div>
    </header>

    <div class="course-tabs">
        <div class="container">
            <div class="d-flex align-items-center justify-content-between gap-3">
                <nav class="nav" id="courseTabs" aria-label="<@spring.message "course.tabs.label"/>">
                    <#if hasAbout><a class="nav-link" href="#about"><@spring.message "course.audience.eyebrow"/></a></#if>
                    <#if results?has_content><a class="nav-link" href="#results"><@spring.message "course.tabs.results"/></a></#if>
                    <a class="nav-link" href="#program"><@spring.message "course.program.eyebrow"/></a>
                    <#if materials?has_content><a class="nav-link" href="#materials"><@spring.message "course.program.materials"/></a></#if>
                    <#if hasSupport><a class="nav-link" href="#support"><@spring.message "course.tabs.support"/></a></#if>
                </nav>
                <div class="course-tabs__buy d-none d-lg-flex" id="tabsBuy">
                    <b>${price}</b>
                    <@buyAction cls="btn btn-primary btn-sm"/>
                </div>
            </div>
        </div>
    </div>

    <#if hasAbout>
        <section class="section section-anchor" id="about">
            <div class="container">
                <div class="row g-4 g-lg-5">
                    <#if audience?has_content>
                        <div class="col-lg-7">
                            <div data-reveal>
                                <span class="eyebrow"><@spring.message "course.audience.eyebrow"/></span>
                                <h2 class="section-title"><@spring.message "course.audience.title"/></h2>
                            </div>
                            <div class="row g-3 mt-2">
                                <#list audience as line>
                                    <div class="col-sm-6" data-reveal style="--d:.${line?counter}s">
                                        <div class="persona"><div class="icon-badge"><i class="bi bi-person"></i></div><p>${line}</p></div>
                                    </div>
                                </#list>
                            </div>
                        </div>
                    </#if>
                    <#if problems?has_content>
                        <div class="col-lg-5" data-reveal="right">
                            <div class="info-card<#if audience?has_content> mt-lg-5</#if>">
                                <h3 class="h4 mb-3"><@spring.message "course.problems.title"/></h3>
                                <ul class="problem-list">
                                    <#list problems as line>
                                        <li><i class="bi bi-check-lg"></i> ${line}</li>
                                    </#list>
                                </ul>
                            </div>
                        </div>
                    </#if>
                </div>
            </div>
        </section>
    </#if>

    <#if results?has_content>
        <section class="section section--dark section-anchor" id="results">
            <div class="container">
                <div class="mb-5" data-reveal>
                    <span class="eyebrow"><@spring.message "course.results.eyebrow"/></span>
                    <h2 class="section-title"><@spring.message "course.results.title"/></h2>
                </div>
                <div class="row g-3 g-lg-4">
                    <#list results as line>
                        <div class="col-sm-6 col-lg-3" data-reveal style="--d:.${line?counter}s">
                            <div class="outcome"><span class="outcome__num">${line?counter?string("00")}</span><p>${line}</p></div>
                        </div>
                    </#list>
                </div>
            </div>
        </section>
    </#if>

    <section class="section section-anchor" id="program">
        <div class="container">
            <div class="row g-4 g-lg-5">
                <div class="col-lg-8">
                    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-4" data-reveal>
                        <div>
                            <span class="eyebrow"><@spring.message "course.program.eyebrow"/></span>
                            <h2 class="section-title mb-1">${f.counted(structure.modules?size, "course.program.modules")}</h2>
                            <p class="text-secondary mb-0"><@spring.message "course.program.hint"/></p>
                        </div>
                        <#if structure.modules?size gt 1>
                            <button type="button" class="btn btn-sm btn-outline-primary" id="toggleAll"
                                    data-expand="<@spring.message "course.program.expandAll"/>"
                                    data-collapse="<@spring.message "course.program.collapseAll"/>">
                                <i class="bi bi-arrows-expand me-1"></i> <@spring.message "course.program.expandAll"/>
                            </button>
                        </#if>
                    </div>
                    <#if structure.modules?has_content>
                        <div class="accordion program-acc" id="programAcc" data-reveal>
                            <#list structure.modules as moduleView>
                                <#assign moduleText = tx.module(moduleView.module)>
                                <div class="accordion-item">
                                    <h3 class="accordion-header">
                                        <button class="accordion-button<#if !moduleView?is_first> collapsed</#if>" type="button"
                                                data-bs-toggle="collapse" data-bs-target="#m${moduleView?counter}"
                                                aria-expanded="${moduleView?is_first?c}" aria-controls="m${moduleView?counter}">
                                            <span class="mod-num">${moduleView.number?string("00")}</span>${moduleText.title}
                                        </button>
                                    </h3>
                                    <div id="m${moduleView?counter}" class="accordion-collapse collapse<#if moduleView?is_first> show</#if>">
                                        <div class="accordion-body">
                                            <#if moduleText.goal?has_content>
                                                <p class="mod-goal mb-0"><i class="bi bi-bullseye"></i> ${moduleText.goal}</p>
                                            <#else>
                                                <p class="mod-goal mb-0 text-secondary"><@spring.message "course.program.noGoal"/></p>
                                            </#if>
                                        </div>
                                    </div>
                                </div>
                            </#list>
                        </div>
                    <#else>
                        <div class="be-empty">
                            <div class="be-empty__icon"><i class="bi bi-collection"></i></div>
                            <p class="mb-0"><@spring.message "course.program.empty"/></p>
                        </div>
                    </#if>
                </div>
                <div class="col-lg-4">
                    <div class="every-module" data-reveal="right">
                        <h3 class="h5 mb-3"><@spring.message "course.program.inEveryModule"/></h3>
                        <div class="d-grid gap-2">
                            <div class="part-tile"><div class="icon-badge"><i class="bi bi-book"></i></div><b><@spring.message "course.program.theory"/></b></div>
                            <div class="part-tile"><div class="icon-badge"><i class="bi bi-person-arms-up"></i></div><b><@spring.message "course.program.practices"/></b></div>
                            <div class="part-tile"><div class="icon-badge"><i class="bi bi-arrow-repeat"></i></div><b><@spring.message "course.program.rituals"/></b></div>
                            <div class="part-tile"><div class="icon-badge"><i class="bi bi-puzzle"></i></div><b><@spring.message "course.program.training"/></b></div>
                            <div class="part-tile"><div class="icon-badge"><i class="bi bi-clipboard2-pulse"></i></div><b><@spring.message "course.program.diagnostics"/></b></div>
                            <div class="part-tile"><div class="icon-badge"><i class="bi bi-folder2-open"></i></div><b><@spring.message "course.program.materials"/></b></div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <#if materials?has_content>
        <section class="section section--gray section-anchor" id="materials">
            <div class="container">
                <div class="text-center mb-5" data-reveal>
                    <span class="eyebrow"><@spring.message "course.materials.eyebrow"/></span>
                    <h2 class="section-title"><@spring.message "course.materials.title"/></h2>
                </div>
                <div class="row g-3 g-lg-4">
                    <#list materials as line>
                        <div class="col-6 col-lg-3" data-reveal style="--d:.${line?counter}s">
                            <div class="material"><div class="icon-badge"><i class="bi bi-file-earmark-text"></i></div><b>${line}</b></div>
                        </div>
                    </#list>
                </div>
            </div>
        </section>
    </#if>

    <section class="section<#if hasSupport> section-anchor<#else> pt-0</#if>" id="support">
        <div class="container">
            <#if hasSupport>
                <div class="row g-4">
                    <#if curatorHtml?has_content>
                        <div class="col-lg-6" data-reveal="left">
                            <div class="info-card h-100">
                                <span class="eyebrow mb-2"><@spring.message "course.curator.label"/></span>
                                <h2 class="h3"><@spring.message "course.curator.title"/></h2>
                                <div class="content text-secondary" data-zoomable>${curatorHtml?no_esc}</div>
                            </div>
                        </div>
                    </#if>
                    <#if certificateHtml?has_content>
                        <div class="col-lg-6" data-reveal="right">
                            <div class="info-card h-100">
                                <span class="eyebrow mb-2"><@spring.message "course.certificate.title"/></span>
                                <h2 class="h3"><@spring.message "course.certificate.title"/></h2>
                                <div class="content text-secondary" data-zoomable>${certificateHtml?no_esc}</div>                            </div>
                        </div>
                    </#if>
                </div>
            </#if>

            <div class="disclaimer mt-4" data-reveal>
                <i class="bi bi-info-circle text-primary fs-5"></i> <@spring.message "course.page.disclaimer"/>
            </div>

            <div class="final-cta mt-5" data-reveal="zoom">
                <span class="eyebrow text-white-50 justify-content-center"><@spring.message "course.final.eyebrow"/></span>
                <h2 class="section-title mx-auto" style="max-width: 640px">${text.title}</h2>
                <div class="final-cta__price my-3">${price}</div>
                <p class="opacity-75 mb-4">
                    ${f.modulesLabel(structure.modules?size)}<#if course.accessDurationDays??> · <@spring.message "course.buy.access"/> ${course.accessDurationDays?c} <@spring.message "course.buy.days"/></#if>
                </p>
                <div class="d-inline-block"><@buyAction cls="btn btn-lg btn-light text-primary"/></div>
            </div>
        </div>
    </section>

    <div class="buy-bar" id="buyBar">
        <div>
            <b>${price}</b>
            <#if course.accessDurationDays??>
                <small><@spring.message "course.buy.access"/> ${course.accessDurationDays?c} <@spring.message "course.buy.days"/></small>
            </#if>
        </div>
        <@buyAction/>
    </div>

</@l.main>
