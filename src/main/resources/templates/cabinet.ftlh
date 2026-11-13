<#import "macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.home.title") active="home">

    <#if hasCourses>
        <!-- Блок «На сегодня» (147.1) -->
        <section class="card" style="margin-bottom: 24px; display: flex; flex-direction: column; gap: 16px; border-left: 4px solid var(--amber);">
            <h2 style="margin: 0; font-size: 20px;">${c.t("cabinet.today.title")}</h2>

            <#if todayTasks?has_content>
                <ul style="list-style: none; padding: 0; margin: 0; display: flex; flex-direction: column; gap: 10px;">
                    <#list todayTasks as task>
                        <li>
                            <a href="${task.url}" style="display: flex; align-items: center; gap: 12px; padding: 12px 16px; border-radius: 10px; background: var(--bg); border: 1px solid var(--line); font-weight: 600; text-decoration: none; color: var(--ink);">
                                <span style="width: 22px; height: 22px; border-radius: 50%; border: 2px solid var(--line); display: inline-flex; align-items: center; justify-content: center; flex: none;"></span>
                                <span>${task.text}</span>
                                <span style="margin-left: auto; color: var(--moss); font-size: 14px;">→</span>
                            </a>
                        </li>
                    </#list>
                </ul>
            <#else>
                <div style="background: var(--mint); color: var(--moss); padding: 14px 18px; border-radius: 10px; font-weight: 600;">
                    ✓ ${c.t("cabinet.today.allDone")}
                </div>
            </#if>
        </section>

        <section class="card active-course">
            <h2>${c.t("cabinet.home.learning")}</h2>
            <p class="active-course__hint">${c.t("cabinet.home.hint")}</p>

            <h3 class="active-course__title">${courseTitle}</h3>
            <#if lastItem??>
                <p class="active-course__module">${c.t("cabinet.home.module", moduleNumber, moduleCount)}</p>
            </#if>

            <div class="big-bar" role="progressbar" aria-valuenow="${percent?c}" aria-valuemin="0" aria-valuemax="100">
                <div class="big-bar__fill" style="width: ${percent?c}%"></div>
            </div>
            <p class="active-course__percent">${c.t("cabinet.progress", percent)}</p>

            <#if lastItem??>
                <a href="/learn/${course.id?c}/lessons/${lastItem.id?c}" class="btn btn--primary">${c.t("cabinet.home.continue")}</a>
            <#else>
                <p class="active-course__hint">${c.t("cabinet.materials.soon")}</p>
            </#if>
        </section>
    <#else>
        <div class="card" style="text-align: center; padding: 48px 20px;">
            <p style="font-size: 18px; margin-bottom: 20px; color: var(--color-muted);">
                ${c.t("cabinet.courses.empty")}
            </p>
            <a href="/courses" class="btn btn--primary">${c.t("cabinet.courses.browse")}</a>
        </div>
    </#if>

</@c.cabinet>