<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>
<#import "macros/pagination.ftlh" as pg>

<#assign pageTitle><@spring.message "catalog.page.title"/></#assign>

<@l.main title=pageTitle>

    <section class="section">
        <div class="wrap">

            <h1 class="h2">
                <@spring.message "catalog.page.title"/>
            </h1>

            <#if page.content?has_content>

                <div class="grid grid--2">

                    <#list page.content as course>

                        <#assign cover = (course.coverUrl?has_content)?then(
                        course.coverUrl,
                        "/css/images/expert-placeholder.svg"
                        )>

                        <#assign text = cardTexts[course.id?c]!"">

                        <#assign activeModules =
                        course.modules?filter(m -> m.isActive)?size>

                        <div class="course-card ${(course?index % 2 == 0)?then('course-card--blue', 'course-card--mint')}">

                            <img src="${cover}"
                                 alt="${cardTitles[course.id?c]}"
                                 style="width:100%; height:200px; object-fit:cover; border-radius:16px;">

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
                                    ${f.modulesLabel(activeModules)}
                                </span>
                            </span>

                            <div>
                                <span class="course-card__title">
                                    ${cardTitles[course.id?c]}
                                </span>

                                <span class="course-card__text">
                                    <#if text?length gt 200>
                                        ${text[0..199]}…
                                    <#else>
                                        ${text}
                                    </#if>
                                </span>
                            </div>

                            <div class="course-card__foot">

                                <span class="course-card__price">
                                    ${course.price} ${course.currency}
                                </span>

                                <a href="/courses/${course.id?c}"
                                   class="btn btn--primary course-card__btn">

                                    <@spring.message "catalog.card.details"/>

                                    <span class="round-arrow">
                                        <svg width="18"
                                             height="18"
                                             viewBox="0 0 24 24"
                                             fill="none"
                                             stroke="currentColor"
                                             stroke-width="2.4"
                                             stroke-linecap="round"
                                             stroke-linejoin="round"
                                             aria-hidden="true">
                                            <path d="M7 17L17 7M9 7h8v8"/>
                                        </svg>
                                    </span>

                                </a>

                            </div>
                        </div>

                    </#list>

                </div>

                <@pg.pager
                page=page
                url="/courses"
                extra=(direction??)?then("direction=" + direction + "&", "")
                />

            <#else>

                <p>
                    <#if direction??>
                        <@spring.message "catalog.directions.empty"/>
                    <#else>
                        <@spring.message "catalog.page.empty"/>
                    </#if>
                </p>

            </#if>

        </div>
    </section>

</@l.main>