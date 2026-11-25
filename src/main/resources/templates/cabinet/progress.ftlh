<#import "../macros/cabinet.ftlh" as c>

<#macro metric icon label percent=-1 detail="" ring=false>
    <div class="col-sm-6 col-xl-3">
        <div class="metric">
            <div class="metric__head">
                <div class="icon-badge"><i class="bi ${icon}"></i></div>
                <b>${label}</b>
            </div>
            <#if percent gte 0>
                <#if detail?has_content>
                    <span class="metric__what">${detail}</span>
                </#if>
                <#if ring>
                    <div class="mt-auto">
                        <div class="ring-progress" style="--p:${percent?c};--size:76px"><b>${percent}%</b></div>
                    </div>
                <#else>
                    <div class="metric__value mt-auto">${percent}%</div>
                    <div class="be-progress"><span class="be-progress__fill" data-progress="${percent?c}" style="width:0"></span></div>
                </#if>
            <#else>
                <span class="metric__what mt-auto">${c.t("progress.noData")}</span>
            </#if>
        </div>
    </div>
</#macro>

<#macro stateValue label value="">
    <div class="col-sm-6">
        <div class="metric">
            <span class="metric__what">${label}</span>
            <#if value?has_content>
                <div class="metric__value">${c.t("progress.state.value", value?string("0.0"), scaleMax?c)}</div>
            <#else>
                <span class="text-secondary">${c.t("progress.noData")}</span>
            </#if>
        </div>
    </div>
</#macro>

<@c.cabinet title=c.t("cabinet.menu.progress") active="progress" redesign=true>

    <#if courses?has_content>
        <#if courses?size gt 1>
            <nav class="nav be-pills mb-4" aria-label="${c.t("progress.courses")}">
                <#list courses as course>
                    <a href="/cabinet/progress?courseId=${course.id?c}"
                       class="nav-link<#if course.id == selectedCourse.id> active</#if>"
                       <#if course.id == selectedCourse.id>aria-current="page"</#if>>${courseTitles[course.id?c]}</a>
                </#list>
            </nav>
        <#else>
            <p class="cab-page-sub">${courseTitles[selectedCourse.id?c]}</p>
        </#if>

        <div class="be-alert be-alert--info mb-4">
            <i class="bi bi-info-circle"></i>
            <span>${c.t("progress.note")}</span>
        </div>

        <h2 class="h5 mb-1">${c.t("progress.learning.title")}</h2>
        <p class="text-secondary small mb-3">${c.t("progress.learning.hint")}</p>

        <div class="row g-3 mb-4">
            <@metric icon="bi-journal-check" label=c.t("progress.metric.learning") percent=summary.learningPercent!-1
                     detail=c.t("progress.metric.learningDetail") ring=true/>
            <@metric icon="bi-clipboard-check" label=c.t("progress.metric.practices") percent=summary.practicePercent!-1
                     detail=c.t("progress.metric.practicesDetail", summary.practiceApproved, summary.practiceTotal)/>
            <@metric icon="bi-ui-checks" label=c.t("progress.metric.tests") percent=summary.quizPercent!-1
                     detail=c.t("progress.metric.testsDetail", summary.quizTaken, summary.quizTotal)/>
            <@metric icon="bi-clock-history" label=c.t("progress.metric.rituals") percent=summary.ritualPercent!-1
                     detail=c.t("progress.metric.ritualsDetail", summary.ritualDone, summary.ritualPlanned)/>
        </div>

        <section class="panel selfcheck">
            <h2 class="panel__title mb-1">${c.t("progress.state.title")}</h2>
            <p class="text-secondary small">${c.t("progress.state.hint", scaleMin?c, scaleMax?c)}</p>

            <div class="row g-3 mb-3">
                <@stateValue label=c.t("progress.state.first") value=summary.stateFirst!""/>
                <@stateValue label=c.t("progress.state.current") value=summary.stateCurrent!""/>
            </div>

            <a href="/cabinet/state" class="btn btn-sm btn-outline-primary">${c.t("progress.state.link")}</a>
        </section>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-graph-up"></i></div>
            <h3 class="h4">${c.t("progress.empty")}</h3>
            <a href="/courses" class="btn btn-primary">${c.t("progress.toCatalog")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
