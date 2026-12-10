<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/pagination.ftlh" as pg>

<#assign crumbs = [
    {"label": c.t("admin.menu.dashboard"), "url": "/admin"},
    {"label": c.t("admin.articles.title"), "url": ""}
]>

<@a.admin title=c.t("admin.articles.title")
active="articles"
crumbs=crumbs
topActionUrl="/admin/articles/new"
topActionLabel=c.t("admin.articles.new")>

    <#if articleMessage??>
        <div class="be-alert be-alert--success mb-3" role="status">
            <i class="bi bi-check-circle" aria-hidden="true"></i>
            <span>${articleMessage}</span>
        </div>
    </#if>

    <#if articles?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("admin.title")}</th>
                    <th>${c.t("admin.articles.col.publishedAt")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th>${c.t("admin.courses.col.actions")}</th>
                </tr>
                </thead>
                <tbody>
                <#list articles as article>
                    <tr>
                        <td data-label="${c.t("admin.title")}" class="text-break">
                            <strong>${article.title}</strong>
                        </td>
                        <td data-label="${c.t("admin.articles.col.publishedAt")}">
                            <#if article.publishedAt??>${f.dateTime(article.publishedAt)}<#else>—</#if>
                        </td>
                        <td data-label="${c.t("admin.status")}">
                            <form method="post" action="/admin/articles/${article.id?c}/publish"
                                  class="state-switch form-check form-switch">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <input class="form-check-input" type="checkbox" role="switch"
                                       id="article-publish-${article.id?c}"
                                       <#if article.isPublished>checked</#if>
                                       data-auto-submit aria-label="${c.t("admin.status")}">
                                <label class="form-check-label" for="article-publish-${article.id?c}">
                                    <#if article.isPublished>${c.t("admin.courses.published")}<#else>${c.t("admin.courses.draft")}</#if>
                                </label>
                            </form>
                        </td>
                        <td data-label="${c.t("admin.courses.col.actions")}">
                            <div class="row-actions d-flex flex-wrap gap-2 justify-content-end">
                                <a href="/admin/articles/${article.id?c}/edit" class="btn btn-sm btn-outline-primary">
                                    ${c.t("admin.edit")}
                                </a>
                                <#if article.isPublished>
                                    <a href="/blog/${article.id?c}" target="_blank" rel="noopener"
                                       class="btn btn-sm btn-outline-primary">${c.t("admin.courses.onSite")}</a>
                                </#if>
                            </div>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
        <@pg.pager page=page url="/admin/articles" extra=""/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-file-earmark-richtext"></i></div>
            <h2 class="h4">${c.t("admin.articles.empty")}</h2>
            <a href="/admin/articles/new" class="btn btn-primary mt-2">${c.t("admin.articles.new")}</a>
        </div>
    </#if>
</@a.admin>
