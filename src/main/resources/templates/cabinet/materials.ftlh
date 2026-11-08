<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.menu.materials") active="materials" css="materials.css">

    <#if materials?has_content>
        <p class="mat-hint">${c.t("cabinet.materials.hint")}</p>

        <div class="mat-grid">
            <#list materials as m>
                <article class="card mat-card">
                    <span class="mat-card__icon" aria-hidden="true">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M14 3H6a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V9z"/><path d="M14 3v6h6"/></svg>
                        <span class="mat-card__badge">PDF</span>
                    </span>

                    <div class="mat-card__body">
                        <h2 class="mat-card__title">${m.itemTitle}</h2>
                        <p class="mat-card__meta">${m.courseTitle}</p>
                        <p class="mat-card__meta">${m.moduleTitle}</p>
                    </div>

                    <a href="${m.downloadUrl}" class="btn btn--primary mat-card__btn">
                        ${c.t("cabinet.materials.download")}
                    </a>
                </article>
            </#list>
        </div>
    <#else>
        <div class="card mat-empty">
            <p>${c.t("cabinet.materials.empty")}</p>
            <a href="/cabinet/courses" class="btn btn--primary">${c.t("cabinet.menu.courses")}</a>
        </div>
    </#if>

</@c.cabinet>