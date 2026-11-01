<#import "macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.home.title") active="home">

    <#if hasCourses>
        <section class="card active-course">
            <h2>${c.t("cabinet.home.learning")}</h2>
            <p class="active-course__hint">${c.t("cabinet.home.hint")}</p>

            <h3 class="active-course__title">${course.title}</h3>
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
