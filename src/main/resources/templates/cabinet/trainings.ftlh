<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@c.cabinet title=c.t("cabinet.trainings.title") active="trainings" redesign=true>

    <p class="cab-page-sub mt-0">${c.t("cabinet.trainings.subtitle")}</p>

    <#if best??>
        <section class="best-card mb-4">
            <div class="row g-4 align-items-center">
                <div class="col-lg-5">
                    <span class="eyebrow mb-2"><i class="bi bi-star-fill"></i> ${c.t("cabinet.trainings.bestHeader")}</span>
                    <h2 class="h3 mb-1">${best.moduleItem.title}</h2>
                    <p class="opacity-75 mb-3">${best.moduleItem.module.course.title}</p>
                    <a href="/learn/${best.moduleItem.module.course.id?c}/lessons/${best.moduleItem.id?c}" class="btn btn-light text-primary">
                        ${c.t("cabinet.trainings.trainMore")} <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </div>
                <div class="col-lg-7">
                    <div class="row g-2">
                        <div class="col-4">
                            <div class="best-stat">
                                <small>${c.t("cabinet.trainings.col.time")}</small>
                                <b>${(best.reactionTimeMs / 1000)?string["0.0"]} ${c.t("cabinet.trainings.seconds")}</b>
                            </div>
                        </div>
                        <div class="col-4">
                            <div class="best-stat">
                                <small>${c.t("cabinet.trainings.col.accuracy")}</small>
                                <b>${best.accuracyPercentage?string["0.0"]}%</b>
                            </div>
                        </div>
                        <div class="col-4">
                            <div class="best-stat">
                                <small>${c.t("cabinet.trainings.col.date")}</small>
                                <b class="fs-6">${f.dateTime(best.createdAt)}</b>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </#if>

    <#if lastAttempts?? && (lastAttempts?size >= 2) && bestChartTimeMs??>
        <section class="panel mb-4">
            <div class="d-flex justify-content-between flex-wrap gap-2 mb-3">
                <div>
                    <h2 class="h5 mb-1">${c.t("cabinet.trainings.chart.title")}</h2>
                    <small class="text-secondary">${lastAttempts[0].moduleItem.title}</small>
                </div>
                <small class="text-secondary">${c.t("cabinet.trainings.chart.subtitle")}</small>
            </div>
            <div class="spark" role="img" aria-label="${c.t('cabinet.trainings.chart.title')}" >
                <#list lastAttempts as attempt>
                    <#assign percent = (100 * bestChartTimeMs / attempt.reactionTimeMs)?round>
                    <#assign barHeight = (percent < 20)?then(20, percent)>
                    <#assign tip = (attempt.reactionTimeMs / 1000)?string["0.0"] + " " + c.t("cabinet.trainings.seconds") + " · " + f.dateTime(attempt.createdAt)>
                    <span class="<#if attempt.reactionTimeMs == bestChartTimeMs>is-best</#if>"
                          style="height:${barHeight?c}%" title="${tip}" aria-label="${tip}"></span>
                </#list>
            </div>
        </section>
    </#if>

    <#if historyPage.content?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("cabinet.trainings.col.date")}</th>
                    <th>${c.t("cabinet.trainings.col.trainer")}</th>
                    <th>${c.t("cabinet.trainings.col.time")}</th>
                    <th>${c.t("cabinet.trainings.col.accuracy")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list historyPage.content as h>
                    <tr>
                        <td data-label="${c.t("cabinet.trainings.col.date")}" class="text-nowrap">${f.dateTime(h.createdAt)}</td>
                        <td data-label="${c.t("cabinet.trainings.col.trainer")}">
                            <b class="d-block">${h.moduleItem.title}</b>
                            <small class="text-secondary">${h.moduleItem.module.course.title}</small>
                        </td>
                        <td data-label="${c.t("cabinet.trainings.col.time")}" class="fw-bold text-nowrap">
                            ${(h.reactionTimeMs / 1000)?string["0.0"]} ${c.t("cabinet.trainings.seconds")}
                        </td>
                        <td data-label="${c.t("cabinet.trainings.col.accuracy")}" class="text-nowrap">${h.accuracyPercentage?string["0.0"]}%</td>
                        <td data-label="" class="text-end">
                            <a href="/learn/${h.moduleItem.module.course.id?c}/lessons/${h.moduleItem.id?c}" class="btn btn-sm btn-outline-primary">
                                ${c.t("cabinet.trainings.toLesson")}
                            </a>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <@pg.bePager page=historyPage url="/cabinet/trainings"/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-grid-3x3"></i></div>
            <p>${c.t("cabinet.trainings.empty")}</p>
            <#if trainingItem??>
                <a href="/learn/${trainingItem.module.course.id?c}/lessons/${trainingItem.id?c}" class="btn btn-primary">
                    ${c.t("cabinet.trainings.startFirst")} <i class="bi bi-arrow-right ms-1"></i>
                </a>
            <#else>
                <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i></a>
            </#if>
        </div>
    </#if>

</@c.cabinet>