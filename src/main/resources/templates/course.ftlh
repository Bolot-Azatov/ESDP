<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>

<@l.main title=text.title>

    <section class="wrap">

        <nav class="crumbs" aria-label="Breadcrumb">

            <a href="/">
                <@spring.message "course.crumbs.home"/>
            </a> /

            <a href="/courses">
                <@spring.message "course.crumbs.courses"/>
            </a> /

            <span>${text.title}</span>
        </nav>

        <div class="course-hero">

            <div class="course-hero__main course-card--blue">

                <#assign directionKey = "home.directions." + course.category.code + ".title">
                <span class="tags">

                    <span class="tag">
                        <#if course.category.code?starts_with("legacy-")>
                            ${course.category.title}
                        <#else>
                            <@spring.message directionKey/>
                        </#if>
                    </span>

                    <span class="tag">
                        <@spring.message "course.hero.course"/>
                        ${course.sortOrder}
                    </span>

                    <span class="tag">
                        ${f.modulesLabel(structure.modules?size)}
                    </span>

                    <span class="tag">
                        <@spring.message "course.hero.online"/>
                    </span>

                </span>

                <h1>${text.title}</h1>

                <#if descriptionHtml?has_content>
                    <link rel="stylesheet" href="/css/content.css">
                    <div class="lead content">${descriptionHtml?no_esc}</div>
                </#if>

                <#if text.formatInfo?has_content
                || text.durationInfo?has_content>

                    <div class="facts">

                        <#if text.formatInfo?has_content>
                            <div class="fact">
                                <span>
                                    <@spring.message "course.facts.format"/>
                                </span>
                                <b>${text.formatInfo}</b>
                            </div>
                        </#if>

                        <#if text.durationInfo?has_content>
                            <div class="fact">
                                <span>
                                    <@spring.message "course.facts.duration"/>
                                </span>
                                <b>${text.durationInfo}</b>
                            </div>
                        </#if>

                    </div>

                </#if>

            </div>

            <aside class="card buy-card">

                <#if course.coverUrl?has_content>

                    <img class="buy-card__cover"
                         src="${course.coverUrl}"
                         alt="${text.title}">

                <#else>

                    <div class="buy-card__cover">
                        <@spring.message "course.buy.cover"/>
                    </div>

                </#if>

                <div>

                    <span class="muted">
                        <@spring.message "course.buy.price"/>
                    </span>

                    <div class="buy-card__price">
                        ${course.price?string("#,##0")}
                        ${course.currency}
                    </div>

                    <span class="muted">
                        <@spring.message "course.buy.access"/>
                        ${course.accessDurationDays}
                        <@spring.message "course.buy.days"/>
                    </span>

                </div>

                <#if hasAccess>

                    <p class="buy-card__status">
                        <@spring.message "course.buy.available"/>
                    </p>

                    <a class="btn btn--primary btn--block"
                       href="/cabinet">

                        <@spring.message "course.buy.startLearning"/>
                    </a>

                <#elseif currentUser??>

                    <form method="post"
                          action="/courses/${course.id}/buy">

                        <#if _csrf??>
                            <input type="hidden"
                                   name="${_csrf.parameterName}"
                                   value="${_csrf.token}"/>
                        </#if>

                        <button class="btn btn--primary btn--block"
                                type="submit">

                            <@spring.message "course.buy.buyCourse"/>

                        </button>

                    </form>

                <#else>

                    <a class="btn btn--primary btn--block"
                       href="/courses/${course.id}/buy">

                        <@spring.message "course.buy.loginBuy"/>
                    </a>

                    <p class="buy-hint">
                        <@spring.message "course.buy.loginHint"/>
                    </p>

                </#if>

                <a class="btn btn--ghost btn--block"
                   href="#program">

                    <@spring.message "course.buy.viewProgram"/>
                </a>

            </aside>

        </div>
    </section>


<#-- Для кого курс и какие проблемы решает -->
    <#if text.audience?has_content || text.problems?has_content>

        <section class="section">
            <div class="wrap">

                <#if text.audience?has_content>

                    <div class="section__head">

                        <span class="eyebrow">
                            <@spring.message "course.audience.eyebrow"/>
                        </span>

                        <h2 class="h2">
                            <@spring.message "course.audience.title"/>
                        </h2>

                    </div>

                    <div class="audience">

                        <#assign n = 0>

                        <#list text.audience?split("\n") as line>

                            <#if line?trim?has_content>

                                <#assign n = n + 1>

                                <div>
                                    <b>${n?string("00")}</b>
                                    ${line?trim}
                                </div>

                            </#if>

                        </#list>

                    </div>

                </#if>

                <#if text.problems?has_content>

                    <h3 class="course-subtitle">
                        <@spring.message "course.problems.title"/>
                    </h3>

                    <div class="chips">

                        <#list text.problems?split("\n") as line>

                            <#if line?trim?has_content>
                                <span class="chip">${line?trim}</span>
                            </#if>

                        </#list>

                    </div>

                </#if>

            </div>
        </section>

    </#if>


<#-- Результаты обучения -->
    <#if text.results?has_content>

        <section class="section section--soft">

            <div class="wrap split">

                <div class="split__head">

                    <span class="eyebrow">
                        <@spring.message "course.results.eyebrow"/>
                    </span>

                    <h2 class="h2">
                        <@spring.message "course.results.title"/>
                    </h2>

                </div>

                <div class="split__body">

                    <ul class="checklist">

                        <#list text.results?split("\n") as line>

                            <#if line?trim?has_content>
                                <li>✓ ${line?trim}</li>
                            </#if>

                        </#list>

                    </ul>

                </div>

            </div>

        </section>

    </#if>


<#-- Программа курса -->
    <section class="section" id="program">

        <div class="wrap">

            <div class="section__head section__head--row">

                <div>

                    <span class="eyebrow">
                        <@spring.message "course.program.eyebrow"/>
                    </span>

                    <h2 class="h2">
                        ${f.counted(structure.modules?size, "course.program.modules")}
                    </h2>

                </div>

                <span class="muted">
                    <@spring.message "course.program.hint"/>
                </span>

            </div>

            <div class="accordion">

                <#list structure.modules as moduleView>

                    <details class="acc__item"
                             <#if moduleView?is_first>open</#if>>

                        <summary class="acc__btn">

                            <span class="acc__num">
                                ${moduleView.number}
                            </span>

                            <span class="acc__title">
                                ${tx.module(moduleView.module).title}
                            </span>

                            <span class="acc__sign"
                                  aria-hidden="true"></span>

                        </summary>

                        <#if tx.module(moduleView.module).goal?has_content>

                            <div class="acc__panel">
                                ${tx.module(moduleView.module).goal}
                            </div>

                        </#if>

                    </details>

                </#list>

            </div>

            <h3 class="course-subtitle">
                <@spring.message "course.program.inEveryModule"/>
            </h3>

            <div class="chips">

                <span class="chip">
                    <@spring.message "course.program.theory"/>
                </span>

                <span class="chip">
                    <@spring.message "course.program.practices"/>
                </span>

                <span class="chip">
                    <@spring.message "course.program.rituals"/>
                </span>

                <span class="chip">
                    <@spring.message "course.program.training"/>
                </span>

                <span class="chip">
                    <@spring.message "course.program.diagnostics"/>
                </span>

                <span class="chip">
                    <@spring.message "course.program.materials"/>
                </span>

            </div>

        </div>

    </section>


<#-- Материалы, куратор и сертификат -->
    <#if text.materialsInfo?has_content
    || text.curatorInfo?has_content
    || text.certificateRules?has_content>

        <section class="section section--soft">

            <div class="wrap">

                <#if text.materialsInfo?has_content>

                    <div class="section__head">

                        <span class="eyebrow">
                            <@spring.message "course.materials.eyebrow"/>
                        </span>

                        <h2 class="h2">
                            <@spring.message "course.materials.title"/>
                        </h2>

                    </div>

                    <div class="materials">

                        <#list text.materialsInfo?split("\n") as line>

                            <#if line?trim?has_content>
                                <div class="card material">
                                    ${line?trim}
                                </div>
                            </#if>

                        </#list>

                    </div>

                </#if>


                <#if text.curatorInfo?has_content>

                    <div class="curator-band">

                        <span class="avatar">
                            <@spring.message "course.curator.label"/>
                        </span>

                        <div class="curator-band__text">

                            <b>
                                <@spring.message "course.curator.title"/>
                            </b>

                            <p>${text.curatorInfo}</p>

                        </div>

                    </div>

                </#if>


                <#if text.certificateRules?has_content>

                    <div class="cert">

                        <span class="cert__icon"
                              aria-hidden="true">🎓</span>

                        <div>

                            <b>
                                <@spring.message "course.certificate.title"/>
                            </b>

                            <span>${text.certificateRules}</span>

                        </div>

                    </div>

                </#if>

            </div>

        </section>

    </#if>


    <section class="wrap">

        <p class="disclaimer">
            <@spring.message "course.page.disclaimer"/>
        </p>

    </section>

</@l.main>
