<#import "../macros/cabinet.ftlh" as c>

<#macro metric label percent=-1 detail="">
    <div class="progress-metric">
        <div class="progress-metric__head">
            <span class="progress-metric__label">${label}</span>
            <#if percent gte 0>
                <b class="progress-metric__value">${percent}%</b>
            <#else>
                <span class="progress-metric__empty">${c.t("progress.noData")}</span>
            </#if>
        </div>
        <#if percent gte 0>
            <div class="bar"><i style="width:${percent}%"></i></div>
            <#if detail?has_content>
                <p class="progress-metric__detail">${detail}</p>
            </#if>
        </#if>
    </div>
</#macro>

<#macro stateValue value="">
    <#if value?has_content>
        <b class="progress-state__value">${c.t("progress.state.value", value?string("0.0"), scaleMax?c)}</b>
    <#else>
        <span class="progress-metric__empty">${c.t("progress.noData")}</span>
    </#if>
</#macro>

<@c.cabinet title=c.t("cabinet.menu.progress") active="progress" css="progress.css">

    <#if courses?has_content>
        <#if courses?size gt 1>
            <nav class="progress-courses" aria-label="${c.t("progress.courses")}">
                <#list courses as course>
                    <a href="/cabinet/progress?courseId=${course.id?c}"
                       class="progress-courses__item<#if course.id == selectedCourse.id> is-active</#if>"
                       <#if course.id == selectedCourse.id>aria-current="page"</#if>>${courseTitles[course.id?c]}</a>
                </#list>
            </nav>
        <#else>
            <p class="progress-course">${courseTitles[selectedCourse.id?c]}</p>
        </#if>

        <section class="card progress-block">
            <h2 class="progress-block__title">${c.t("progress.learning.title")}</h2>
            <p class="progress-block__hint">${c.t("progress.learning.hint")}</p>

            <div class="progress-metrics">
                <@metric label=c.t("progress.metric.learning") percent=summary.learningPercent!-1
                         detail=c.t("progress.metric.learningDetail")/>
                <@metric label=c.t("progress.metric.practices") percent=summary.practicePercent!-1
                         detail=c.t("progress.metric.practicesDetail", summary.practiceApproved, summary.practiceTotal)/>
                <@metric label=c.t("progress.metric.tests") percent=summary.quizPercent!-1
                         detail=c.t("progress.metric.testsDetail", summary.quizTaken, summary.quizTotal)/>
                <@metric label=c.t("progress.metric.rituals") percent=summary.ritualPercent!-1
                         detail=c.t("progress.metric.ritualsDetail", summary.ritualDone, summary.ritualPlanned)/>
            </div>
        </section>

        <section class="card progress-block progress-block--state">
            <h2 class="progress-block__title">${c.t("progress.state.title")}</h2>
            <p class="progress-block__hint">${c.t("progress.state.hint", scaleMin?c, scaleMax?c)}</p>

            <div class="progress-state">
                <div class="progress-state__item">
                    <span class="progress-metric__label">${c.t("progress.state.first")}</span>
                    <@stateValue value=summary.stateFirst!""/>
                </div>
                <div class="progress-state__item">
                    <span class="progress-metric__label">${c.t("progress.state.current")}</span>
                    <@stateValue value=summary.stateCurrent!""/>
                </div>
            </div>

            <a href="/cabinet/state" class="btn btn-secondary">${c.t("progress.state.link")}</a>
        </section>

        <p class="progress-note">${c.t("progress.note")}</p>
    <#else>
        <div class="card progress-empty">
            <p>${c.t("progress.empty")}</p>
            <a href="/courses" class="btn btn--primary">${c.t("progress.toCatalog")}</a>
        </div>
    </#if>

</@c.cabinet>
