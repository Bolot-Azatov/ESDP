<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<@a.admin title=c.t("admin.menu.feedback")
pageTitle=c.t("admin.feedback.title")
subtitle=c.t("admin.feedback.hint")
active="feedback">

    <#if messages?has_content>
        <p class="text-secondary small fw-bold mb-2">${c.t("admin.feedback.total", page.totalElements?c)}</p>

        <div class="d-grid gap-3 mb-3">
            <#list messages as m>
                <#assign cleanName = (m.name!'')?trim>
                <#assign mInitial = (cleanName?has_content)?then(cleanName?substring(0, 1)?upper_case, "?")>
                <article class="panel req-card" data-reveal>
                    <div class="req-card__head">
                        <span class="avatar avatar--sm">${mInitial}</span>
                        <b>${m.name}</b>
                        <div class="req-card__meta ms-auto">
                            <a href="mailto:${m.email}"><i class="bi bi-envelope me-1"></i>${m.email}</a>
                            <span><i class="bi bi-clock me-1"></i>${f.dateTime(m.createdAt)}</span>
                        </div>
                    </div>
                    <div class="req-card__body">${m.message}</div>
                    <div>
                        <a href="mailto:${m.email}" class="btn btn-sm btn-outline-primary">
                            <i class="bi bi-reply me-1"></i> ${c.t("admin.feedback.reply")}
                        </a>
                    </div>
                </article>
            </#list>
        </div>

        <@pg.pager page=page url="/admin/feedback"/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-envelope"></i></div>
            <h2 class="h4">${c.t("admin.feedback.empty")}</h2>
        </div>
    </#if>

</@a.admin>