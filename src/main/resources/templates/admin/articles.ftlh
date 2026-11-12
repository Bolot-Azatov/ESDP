<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.articles.title")>
    <link rel="stylesheet" href="/css/admin-courses.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.articles.title")}</h1>
                </div>
                <a href="/admin/articles/new" class="admin-btn">${c.t("admin.articles.new")}</a>
            </div>

            <#if articleMessage??>
                <div class="alert alert--success">${articleMessage}</div>
            </#if>

            <#if articles?has_content>
                <div class="card courses-table-wrap">
                    <table class="admin-table">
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
                                <td><strong>${article.title}</strong></td>
                                <td><#if article.publishedAt??>${f.dateTime(article.publishedAt)}<#else>—</#if></td>
                                <td>
                                    <#if article.isPublished>
                                        <span class="courses-status courses-status--on">${c.t("admin.courses.published")}</span>
                                    <#else>
                                        <span class="courses-status courses-status--off">${c.t("admin.courses.draft")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="courses-actions">
                                        <a href="/admin/articles/${article.id?c}/edit" class="admin-btn">${c.t("admin.edit")}</a>
                                        <#if article.isPublished>
                                            <a href="/blog/${article.id?c}" class="admin-btn" target="_blank">${c.t("admin.courses.onSite")}</a>
                                        </#if>
                                        <form method="post" action="/admin/articles/${article.id?c}/publish">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <#if article.isPublished>
                                                <button type="submit" class="admin-btn admin-btn--danger">${c.t("admin.courses.unpublish")}</button>
                                            <#else>
                                                <button type="submit" class="admin-btn">${c.t("admin.courses.publish")}</button>
                                            </#if>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <@pg.pager page=page url="/admin/articles" extra=""/>
            <#else>
                <div class="card">${c.t("admin.articles.empty")}</div>
            </#if>
        </div>
    </section>
</@l.main>
