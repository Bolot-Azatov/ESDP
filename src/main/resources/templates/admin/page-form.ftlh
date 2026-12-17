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

    <form enctype="multipart/form-data" method="post" action="/admin/pages/${slug}?lang=${pageLang}" class="card p-3 p-md-4">
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <div class="mb-3">
            <label class="form-label req" for="pageTitle">${c.t("admin.pages.field.title")}</label>
            <input class="form-control" type="text" id="pageTitle" name="title" maxlength="200" value="${(pageForm.title)!''}" required>
            <@af.errors "pageForm.title"/>
        </div>

        <#if slug == "expert" || slug == "about">
            <div class="mb-3">
                <label class="form-label" for="pageSubtitle">${c.t("admin.pages.field.subtitle")}</label>
                <input class="form-control" type="text" id="pageSubtitle" name="subtitle" maxlength="300" value="${(pageForm.subtitle)!''}">
                <div class="form-text">${c.t("admin.pages.hint.subtitle." + slug)}</div>
                <@af.errors "pageForm.subtitle"/>
            </div>

            <div class="mb-3">
                <label class="form-label" for="pageSummary">${c.t("admin.pages.field.summary")}</label>
                <textarea class="form-control" id="pageSummary" name="summary" maxlength="2000" rows="4">${(pageForm.summary)!''}</textarea>
                <div class="form-text">${c.t("admin.pages.hint.summary." + slug)}</div>
                <@af.errors "pageForm.summary"/>
            </div>
        </#if>

        <#if slug == "expert">
            <div class="mb-3">
                <label class="form-label" for="photoFile">${c.t("admin.pages.field.photo")}</label>
                <#if (pageForm.imageUrl)?has_content>
                    <div class="mb-2">
                        <img src="${pageForm.imageUrl}" alt="${(pageForm.title)!''}" style="max-width:180px;border-radius:12px">
                    </div>
                </#if>
                <input class="form-control" type="file" id="photoFile" name="photoFile" accept="image/jpeg,image/png,image/webp">
                <div class="form-text">${c.t("admin.pages.hint.photo")}</div>
                <@af.errors "pageForm"/>
            </div>
        </#if>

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
