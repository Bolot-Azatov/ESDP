<#import "layout.ftlh" as l>
<@l.main title="Все курсы">
    <section class="section">
        <div class="wrap">
            <h1 class="h2">Все курсы</h1>

            <#if courses?has_content>
                <div class="grid grid--2">
                    <#list courses as course>
                        <#assign cover = (course.coverUrl?has_content)?then(course.coverUrl, "/css/images/expert-placeholder.svg")>
                        <#assign text = cardTexts[course.id?c]!"">
                        <#assign activeModules = course.modules?filter(m -> m.isActive)?size>

                        <div class="course-card ${(course?index % 2 == 0)?then('course-card--blue', 'course-card--mint')}">
                            <img src="${cover}" alt="${course.title}"
                                 style="width:100%; height:200px; object-fit:cover; border-radius:16px;">

                            <span class="tags">
                                <span class="tag">${activeModules} модулей</span>
                            </span>

                            <div>
                                <span class="course-card__title">${course.title}</span>
                                <span class="course-card__text">
                                    <#if text?length gt 200>${text[0..199]}…<#else>${text}</#if>
                                </span>
                            </div>

                            <div class="course-card__foot">
                                <span class="course-card__price">${course.price} ${course.currency}</span>
                                <a href="/courses/${course.id}" class="btn btn--primary course-card__btn">
                                    Подробнее
                                    <span class="round-arrow">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                                             stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                            <path d="M7 17L17 7M9 7h8v8"/>
                                        </svg>
                                    </span>
                                </a>
                            </div>
                        </div>
                    </#list>
                </div>
            <#else>
                <p>Курсы скоро появятся</p>
            </#if>
        </div>
    </section>
</@l.main>