<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>

<#assign urls = {"about":"/about", "expert":"/expert", "corporate":"/corporate", "legal-offer":"/legal/offer", "legal-privacy":"/legal/privacy", "legal-personal-data":"/legal/personal-data"}>

<@a.admin title=c.t("admin.pages.title")
pageTitle=c.t("admin.pages.title")
subtitle=c.t("admin.pages.subtitle")
active="pages">

    <div class="be-table-wrap mb-3">
        <table class="be-table adm-table be-table--stack">
            <thead>
            <tr>
                <th>${c.t("admin.pages.col.page")}</th>
                <th>${c.t("admin.pages.col.url")}</th>
                <th>${c.t("admin.pages.col.updated")}</th>
                <th></th>
            </tr>
            </thead>
            <tbody>
            <#list pages as page>
                <tr>
                    <td data-label="${c.t("admin.pages.col.page")}"><b>${page.title}</b></td>
                    <td data-label="${c.t("admin.pages.col.url")}">
                        <a href="${urls[page.slug]!"/"}" target="_blank" rel="noopener">${urls[page.slug]!page.slug}</a>
                    </td>
                    <td data-label="${c.t("admin.pages.col.updated")}">
                        <#if page.updatedAt??>${f.dateTime(page.updatedAt)}<#else>—</#if>
                    </td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-primary" href="/admin/pages/${page.slug}">
                            <i class="bi bi-pencil me-1"></i>${c.t("admin.pages.edit")}
                        </a>
                    </td>
                </tr>
            </#list>
            </tbody>
        </table>
    </div>
</@a.admin>
