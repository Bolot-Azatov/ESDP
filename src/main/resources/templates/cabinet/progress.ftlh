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

        <div class="row g-3">
            <#if (summary.modules)?? && summary.modules?has_content>
                <div class="col-xl-7">
                    <section class="panel h-100">
                        <h2 class="panel__title">${c.t("progress.modules.title")}</h2>
                        <#list summary.modules as m>
                            <div class="mod-progress">
                                <span class="mod-num<#if m.completed> is-done</#if>"><#if m.completed><i class="bi bi-check-lg"></i><#else>${m.number?string("00")}</#if></span>
                                <div class="min-w-0">
                                    <div class="text-truncate fw-semibold">${moduleTitles[m.module.id?c]!m.module.title}</div>
                                    <div class="be-progress be-progress--sm mt-1"><span class="be-progress__fill" data-progress="${m.percent?c}" style="width:0"></span></div>
                                </div>
                                <b>${c.t("progress.modules.items", m.completedItems, m.totalItems)}</b>
                            </div>
                        </#list>
                    </section>
                </div>
            </#if>
            <div class="<#if (summary.modules)?? && summary.modules?has_content>col-xl-5<#else>col-12</#if>">
                <section class="panel selfcheck h-100">
                    <h2 class="panel__title mb-1">${c.t("progress.state.title")}</h2>
                    <p class="text-secondary small">${c.t("progress.state.hint", scaleMin?c, scaleMax?c)}</p>

                    <div class="row g-3 mb-3">
                        <@stateValue label=c.t("progress.state.first") value=summary.stateFirst!""/>
                        <@stateValue label=c.t("progress.state.current") value=summary.stateCurrent!""/>
                    </div>

                    <#if (summary.stateWeeks)?? && summary.stateWeeks?has_content>
                        <h3 class="h6 mb-0">${c.t("progress.state.chart")}</h3>
                        <div class="state-bars mb-3">
                            <#list summary.stateWeeks as w>
                                <div class="state-bars__col">
                                    <div class="state-bars__track">
                                        <#if w.average??>
                                            <span class="state-bars__value">${w.average?string("0.0")}</span>
                                            <span class="state-bars__bar" style="height:${(w.average * 100 / scaleMax)?round?c}%"></span>
                                        <#else>
                                            <span class="state-bars__bar is-empty"></span>
                                        </#if>
                                    </div>
                                    <span class="state-bars__label">${w.label}</span>
                                </div>
                            </#list>
                        </div>
                    </#if>

                    <a href="/cabinet/state" class="btn btn-sm btn-outline-primary">${c.t("progress.state.link")}</a>
                </section>
            </div>
        </div>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-graph-up"></i></div>
            <h3 class="h4">${c.t("progress.empty")}</h3>
            <a href="/courses" class="btn btn-primary">${c.t("progress.toCatalog")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
