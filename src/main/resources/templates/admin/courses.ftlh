<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.courses.title")>
    <link rel="stylesheet" href="/css/admin-courses.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.courses.title")}</h1>
                </div>
                <a href="/admin/courses/new" class="admin-btn">${c.t("admin.courses.new")}</a>
            </div>

            <#if courseMessage??>
                <div class="alert alert--success">${courseMessage}</div>
            </#if>

            <#if courses?has_content>
                <div class="card courses-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>${c.t("admin.courses.col.order")}</th>
                            <th>${c.t("admin.title")}</th>
                            <th>${c.t("admin.courses.col.price")}</th>
                            <th>${c.t("admin.courses.col.access")}</th>
                            <th>${c.t("admin.status")}</th>
                            <th>${c.t("admin.courses.col.actions")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list courses as course>
                            <tr>
                                <td>${course.sortOrder}</td>
                                <td><strong>${course.title}</strong></td>
                                <td>${course.price} ${course.currency}</td>
                                <td>${c.t("admin.courses.days", course.accessDurationDays?c)}</td>
                                <td>
                                    <#if course.isPublished>
                                        <span class="courses-status courses-status--on">${c.t("admin.courses.published")}</span>
                                    <#else>
                                        <span class="courses-status courses-status--off">${c.t("admin.courses.draft")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="courses-actions">
                                        <a href="/admin/courses/${course.id?c}/edit" class="admin-btn">${c.t("admin.edit")}</a>
                                        <a href="/admin/courses/${course.id?c}/modules" class="admin-btn">${c.t("admin.courses.modules")}</a>
                                        <#if course.isPublished>
                                            <a href="/courses/${course.id?c}" class="admin-btn" target="_blank">${c.t("admin.courses.onSite")}</a>
                                        </#if>
                                        <form method="post" action="/admin/courses/${course.id?c}/publish">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <#if course.isPublished>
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

                <@pg.pager page=page url="/admin/courses" extra=""/>
            <#else>
                <div class="card">${c.t("admin.courses.empty")}</div>
            </#if>
        </div>
    </section>
</@l.main>
