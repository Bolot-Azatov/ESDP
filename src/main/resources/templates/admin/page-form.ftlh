<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/admin-form.ftlh" as af>

<#assign urls = {"about":"/about", "expert":"/expert", "corporate":"/corporate", "legal-offer":"/legal/offer", "legal-privacy":"/legal/privacy", "legal-personal-data":"/legal/personal-data"}>

<@a.admin title=c.t("admin.pages.editTitle")
pageTitle=c.t("admin.pages.editTitle")
subtitle=(urls[slug]!slug)
active="pages"
topActionUrl="/admin/pages"
topActionLabel=c.t("admin.pages.back")
topActionIcon="bi-arrow-left"
hasRichEditor=true>

    <#if pageSuccess??>
        <div class="be-alert be-alert--success mb-3"><i class="bi bi-check-circle"></i><span>${pageSuccess}</span></div>
    </#if>

    <div class="d-flex flex-wrap gap-2 mb-3">
        <#list pageLanguages as language>
            <a href="/admin/pages/${slug}?lang=${language.code}"
               class="btn btn-sm <#if language.code == pageLang>btn-primary<#else>btn-outline-primary</#if>">
                ${language.code?upper_case} · ${language.label}
            </a>
        </#list>
        <a href="${urls[slug]!"/"}?lang=${pageLang}" target="_blank" rel="noopener" class="btn btn-sm btn-outline-secondary ms-auto">
            <i class="bi bi-box-arrow-up-right me-1"></i>${c.t("admin.pages.open")}
        </a>
    </div>

    <form method="post" action="/admin/pages/${slug}?lang=${pageLang}" class="card p-3 p-md-4">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <div class="mb-3">
            <label class="form-label req" for="pageTitle">${c.t("admin.pages.field.title")}</label>
            <input class="form-control" type="text" id="pageTitle" name="title" maxlength="200" value="${(pageForm.title)!''}" required>
            <@af.errors "pageForm.title"/>
        </div>

        <div class="mb-3">
            <label class="form-label" for="pageContent">${c.t("admin.pages.field.content")}</label>
            <textarea class="form-control" id="pageContent" name="content" data-rich-editor="420" rows="14">${(pageForm.content)!''}</textarea>
            <@af.errors "pageForm.content"/>
        </div>

        <div>
            <button type="submit" class="btn btn-primary"><i class="bi bi-check2 me-1"></i>${c.t("admin.save")}</button>
        </div>
    </form>

</@a.admin>
