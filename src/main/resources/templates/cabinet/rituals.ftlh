<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.menu.rituals") active="rituals" css="content.css" redesign=true>
    <#if rituals?has_content>
        <div class="d-grid gap-3">
            <#list rituals as r>
                <article class="panel ritual-card" data-reveal>
                    <div class="d-flex flex-wrap justify-content-between gap-2 align-items-start">
                        <div>
                            <small class="text-secondary fw-bold">${r.courseTitle}</small>
                            <h2 class="h4 mt-1 mb-0">${r.title}</h2>
                        </div>
                        <#if r.completedCount gte r.targetFrequency>
                            <span class="tag tag--success">
                                <i class="bi bi-check2"></i> ${c.t("cabinet.rituals.targetReached")} (${r.completedCount}/${r.targetFrequency})
                            </span>
                        <#else>
                            <span class="tag tag--blue">
                                ${c.t("cabinet.rituals.progress", r.completedCount, r.targetFrequency)}
                            </span>
                        </#if>
                    </div>

                    <#if r.instructions?has_content>
                        <div class="ritual-card__instr content" style="white-space: normal;">
                            <#if ritualInstructionsHtml?? && ritualInstructionsHtml[r.ritualId?c]??>
                                ${ritualInstructionsHtml[r.ritualId?c]?no_esc}
                            <#else>
                                ${r.instructions}
                            </#if>
                        </div>
                    </#if>

                    <div class="d-flex flex-wrap justify-content-between align-items-end gap-3">
                        <div class="week" aria-label="${c.t("cabinet.rituals.week.aria")}">
                            <#list r.days as d>
                                <#assign dayNum = (d.dayOfWeek)!(d.date.dayOfWeek.value)>
                                <#assign isFuture = (d.future)!(d.date.isAfter(.now?date))>
                                <div class="week__day<#if d.today> is-today</#if><#if isFuture> is-future</#if>">
                                    <div class="week__box<#if d.completed> is-done</#if><#if d.today> is-today</#if><#if isFuture> is-future</#if>"
                                         title="${d.date}">
                                        <#if d.completed><i class="bi bi-check-lg"></i></#if>
                                    </div>
                                    ${c.t("cabinet.rituals.day." + dayNum)}
                                </div>
                            </#list>
                        </div>

                        <div>
                            <#if r.doneToday>
                                <span class="done-pill">
                                    <i class="bi bi-check-circle-fill"></i> ${c.t("lesson.ritual.doneToday")}
                                </span>
                            <#else>
                                <form method="post" action="/cabinet/rituals/${r.ritualId?c}/done" data-single-submit>
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="btn btn-primary">
                                        <i class="bi bi-check2-circle me-1"></i> ${c.t("lesson.ritual.markDone")}
                                    </button>
                                </form>
                            </#if>
                        </div>
                    </div>
                </article>
            </#list>
        </div>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-clock-history"></i></div>
            <h2 class="h4">${c.t("cabinet.rituals.emptyTitle")}</h2>
            <p>${c.t("cabinet.rituals.empty")}</p>
            <a href="/cabinet/courses" class="btn btn-primary">
                ${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i>
            </a>
        </div>
    </#if>
</@c.cabinet>