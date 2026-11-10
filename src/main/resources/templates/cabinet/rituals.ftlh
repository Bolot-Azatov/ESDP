<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.menu.rituals") active="rituals">
    <div style="display: flex; flex-direction: column; gap: 20px;">
        <#if rituals?has_content>
            <#list rituals as r>
                <article class="card" style="display: flex; flex-direction: column; gap: 16px;">
                    <div style="display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 10px;">
                        <div>
                            <span class="muted" style="font-size: 13px;">${r.courseTitle}</span>
                            <h2 style="margin: 4px 0 0; font-size: 20px;">${r.title}</h2>
                        </div>
                        <span style="font-size: 14px; font-weight: 600; color: var(--moss); background: var(--mint); padding: 4px 12px; border-radius: 999px;">
                            ${c.t("cabinet.rituals.progress", r.completedCount, r.targetFrequency)}
                        </span>
                    </div>

                    <#if r.instructions?has_content>
                        <p style="margin: 0; color: var(--mut); font-size: 15px; white-space: pre-line;">${r.instructions}</p>
                    </#if>

                    <div style="display: flex; flex-wrap: wrap; align-items: center; justify-content: space-between; gap: 16px; padding-top: 12px; border-top: 1px solid var(--line);">
                        <!-- 7 квадратиков за неделю -->
                        <div style="display: flex; gap: 8px; align-items: center;">
                            <#list r.days as d>
                                <div style="display: flex; flex-direction: column; align-items: center; gap: 4px;">
                                    <div style="width: 34px; height: 34px; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 14px; font-weight: 700;
                                    <#if d.completed>
                                            background: var(--moss); color: var(--w); border: 2px solid var(--moss);
                                    <#elseif d.today>
                                            background: var(--w); color: var(--ink); border: 2px solid var(--amber);
                                    <#else>
                                            background: var(--bg); color: var(--mut); border: 1px solid var(--line);
                                    </#if>"
                                         title="${d.date}">
                                        <#if d.completed>✓<#else></#if>
                                    </div>
                                    <span style="font-size: 11px; color: var(--mut); font-weight: <#if d.today>700<#else>500</#if>;">
                                        ${d.dayName}
                                    </span>
                                </div>
                            </#list>
                        </div>

                        <!-- Кнопка отметки -->
                        <div>
                            <#if r.doneToday>
                                <span class="btn btn-secondary sm" style="cursor: default; opacity: 0.9; color: var(--moss); border-color: var(--moss);">
                                    ✓ ${c.t("lesson.ritual.doneToday")}
                                </span>
                            <#else>
                                <form method="post" action="/cabinet/rituals/${r.ritualId?c}/done" style="margin: 0;">
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="btn btn--primary sm">
                                        ${c.t("lesson.ritual.markDone")}
                                    </button>
                                </form>
                            </#if>
                        </div>
                    </div>
                </article>
            </#list>
        <#else>
            <div class="card" style="text-align: center; padding: 48px 20px;">
                <p style="color: var(--mut); font-size: 16px; margin: 0 0 16px;">
                    ${c.t("cabinet.rituals.empty")}
                </p>
                <a href="/cabinet/courses" class="btn btn--primary">
                    ${c.t("cabinet.menu.courses")}
                </a>
            </div>
        </#if>
    </div>
</@c.cabinet>