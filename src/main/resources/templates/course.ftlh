<#import "layout.ftlh" as l>
<@l.main title=course.title>

    <section class="wrap">
        <nav class="crumbs" aria-label="Навигация">
            <a href="/">Главная</a> / <a href="/courses">Курсы</a> / <span>${course.title}</span>
        </nav>

        <div class="course-hero">
            <div class="course-hero__main course-card--blue">
                <span class="tags">
                    <span class="tag">Курс ${course.sortOrder}</span>
                    <span class="tag">${structure.modules?size} модулей</span>
                    <span class="tag">Онлайн</span>
                </span>

                <h1>${course.title}</h1>

                <#if course.description?has_content>
                    <p class="lead">${course.description}</p>
                </#if>

                <#if course.formatInfo?has_content || course.durationInfo?has_content>
                    <div class="facts">
                        <#if course.formatInfo?has_content>
                            <div class="fact"><span>Формат</span><b>${course.formatInfo}</b></div>
                        </#if>
                        <#if course.durationInfo?has_content>
                            <div class="fact"><span>Продолжительность</span><b>${course.durationInfo}</b></div>
                        </#if>
                    </div>
                </#if>
            </div>

            <aside class="card buy-card">
                <#if course.coverUrl?has_content>
                    <img class="buy-card__cover" src="${course.coverUrl}" alt="${course.title}">
                <#else>
                    <div class="buy-card__cover">Обложка курса</div>
                </#if>
            </aside>
        </div>
    </section>

    <#if course.audience?has_content || course.problems?has_content>
        <section class="section">
            <div class="wrap">
                <#if course.audience?has_content>
                    <div class="section__head">
                        <span class="eyebrow">Для кого</span>
                        <h2 class="h2">Для кого этот курс</h2>
                    </div>
                    <div class="audience">
                        <#assign n = 0>
                        <#list course.audience?split("\n") as line>
                            <#if line?trim?has_content>
                                <#assign n = n + 1>
                                <div><b>${n?string("00")}</b>${line?trim}</div>
                            </#if>
                        </#list>
                    </div>
                </#if>

                <#if course.problems?has_content>
                    <h3 class="course-subtitle">Какие задачи решает курс</h3>
                    <div class="chips">
                        <#list course.problems?split("\n") as line>
                            <#if line?trim?has_content>
                                <span class="chip">${line?trim}</span>
                            </#if>
                        </#list>
                    </div>
                </#if>
            </div>
        </section>
    </#if>

    <#if course.results?has_content>
        <section class="section section--soft">
            <div class="wrap split">
                <div class="split__head">
                    <span class="eyebrow">Результаты обучения</span>
                    <h2 class="h2">После курса вы сможете</h2>
                </div>
                <div class="split__body">
                    <ul class="checklist">
                        <#list course.results?split("\n") as line>
                            <#if line?trim?has_content>
                                <li>✓ ${line?trim}</li>
                            </#if>
                        </#list>
                    </ul>
                </div>
            </div>
        </section>
    </#if>

</@l.main>