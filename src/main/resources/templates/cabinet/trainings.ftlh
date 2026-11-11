<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@c.cabinet title=c.t("cabinet.trainings.title") active="trainings">
    <div style="display: flex; flex-direction: column; gap: 20px;">

        <div>
            <span class="eyebrow">${c.t("cabinet.trainings.eyebrow")}</span>
            <h1 class="h2" style="margin: 0 0 8px;">${c.t("cabinet.trainings.title")}</h1>
            <p class="muted" style="margin: 0;">${c.t("cabinet.trainings.subtitle")}</p>
        </div>

        <#if best??>
            <!-- Карточка с лучшим результатом -->
            <article class="card" style="display: flex; flex-direction: column; gap: 16px; border-left: 4px solid var(--moss);">
                <div style="display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 12px;">
                    <div>
                        <span style="font-size: 13px; font-weight: 700; color: var(--moss); text-transform: uppercase; letter-spacing: 0.05em;">
                            ★ ${c.t("cabinet.trainings.bestHeader")}
                        </span>
                        <h2 style="margin: 4px 0 0; font-size: 20px;">${best.moduleItem.title}</h2>
                        <span class="muted" style="font-size: 13px;">${best.moduleItem.module.course.title}</span>
                    </div>

                    <a href="/learn/${best.moduleItem.module.course.id?c}/lessons/${best.moduleItem.id?c}" class="btn btn--primary sm">
                        ${c.t("cabinet.trainings.trainMore")} →
                    </a>
                </div>

                <div class="grid" style="grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 12px; padding-top: 12px; border-top: 1px solid var(--line);">
                    <div style="background: var(--bg); padding: 12px; border-radius: 10px;">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.trainings.col.time")}</span>
                        <b style="font-size: 20px; color: var(--moss);">${(best.reactionTimeMs / 1000)?string["0.0"]} ${c.t("cabinet.trainings.seconds")}</b>
                    </div>
                    <div style="background: var(--bg); padding: 12px; border-radius: 10px;">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.trainings.col.accuracy")}</span>
                        <b style="font-size: 20px; color: var(--ink);">${best.accuracyPercentage?string["0.0"]}%</b>
                    </div>
                    <div style="background: var(--bg); padding: 12px; border-radius: 10px;">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.trainings.col.date")}</span>
                        <span style="font-size: 14px; font-weight: 600; color: var(--ink);">${f.dateTime(best.createdAt)}</span>
                    </div>
                </div>
            </article>
        </#if>

        <#if historyPage.content?has_content>
            <!-- Таблица всех попыток -->
            <div class="card" style="padding: 0; overflow-x: auto;">
                <table style="width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;">
                    <thead>
                    <tr style="border-bottom: 2px solid var(--line);">
                        <th style="padding: 12px 16px;">${c.t("cabinet.trainings.col.date")}</th>
                        <th style="padding: 12px 14px;">${c.t("cabinet.trainings.col.trainer")}</th>
                        <th style="padding: 12px 14px; text-align: center;">${c.t("cabinet.trainings.col.time")}</th>
                        <th style="padding: 12px 14px; text-align: center;">${c.t("cabinet.trainings.col.accuracy")}</th>
                        <th style="padding: 12px 16px; text-align: right;"></th>
                    </tr>
                    </thead>
                    <tbody>
                    <#list historyPage.content as h>
                        <tr style="border-bottom: 1px solid var(--line);">
                            <td style="padding: 14px 16px; color: var(--color-muted); white-space: nowrap;">
                                ${f.dateTime(h.createdAt)}
                            </td>
                            <td style="padding: 14px 14px;">
                                <div style="font-weight: 600;">${h.moduleItem.title}</div>
                                <div class="muted" style="font-size: 12px;">${h.moduleItem.module.course.title}</div>
                            </td>
                            <td style="padding: 14px 14px; text-align: center; font-weight: 700; color: var(--moss); white-space: nowrap;">
                                ${(h.reactionTimeMs / 1000)?string["0.0"]} ${c.t("cabinet.trainings.seconds")}
                            </td>
                            <td style="padding: 14px 14px; text-align: center; font-weight: 600; white-space: nowrap;">
                                ${h.accuracyPercentage?string["0.0"]}%
                            </td>
                            <td style="padding: 14px 16px; text-align: right; white-space: nowrap;">
                                <a href="/learn/${h.moduleItem.module.course.id?c}/lessons/${h.moduleItem.id?c}" class="btn btn-secondary sm" style="padding: 5px 12px; font-size: 13px;">
                                    ${c.t("cabinet.trainings.toLesson")}
                                </a>
                            </td>
                        </tr>
                    </#list>
                    </tbody>
                </table>
            </div>

            <@pg.pager page=historyPage url="/cabinet/trainings"/>
        <#else>
            <!-- Пустое состояние -->
            <div class="card" style="text-align: center; padding: 48px 20px;">
                <p style="font-size: 16px; color: var(--mut); margin: 0 0 16px;">
                    ${c.t("cabinet.trainings.empty")}
                </p>
                <#if trainingItem??>
                    <a href="/learn/${trainingItem.module.course.id?c}/lessons/${trainingItem.id?c}" class="btn btn--primary">
                        ${c.t("cabinet.trainings.startFirst")}
                    </a>
                <#else>
                    <a href="/cabinet/courses" class="btn btn--primary">
                        ${c.t("cabinet.menu.courses")}
                    </a>
                </#if>
            </div>
        </#if>

    </div>
</@c.cabinet>