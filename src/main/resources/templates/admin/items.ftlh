<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title=c.t("admin.items.title")>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <section class="section">
        <div class="wrap">
            <#assign course = module.course>
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">${c.t("admin.menu.courses")}</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                ${module.title}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.items.title")}</h1>
                    <p class="muted">
                        ${c.t("admin.items.module", module.orderIndex?c, module.title)}
                        <#if !module.isActive>· ${c.t("admin.items.moduleOff")}</#if>
                    </p>
                </div>
                <a href="/admin/modules/${module.id?c}/items/new" class="btn btn--primary sm">${c.t("admin.items.new")}</a>
            </div>

            <#if itemMessage??>
                <div class="alert alert--success adm-alert">${itemMessage}</div>
            </#if>

            <#if items?has_content>
                <div class="card adm-table-wrap">
                    <table class="adm-table">
                        <thead>
                        <tr>
                            <th>№</th>
                            <th>${c.t("admin.items.col.type")}</th>
                            <th>${c.t("admin.title")}</th>
                            <th>${c.t("admin.items.col.mandatory")}</th>
                            <th>${c.t("admin.items.col.video")}</th>
                            <th>${c.t("admin.translation")}</th>
                            <th>${c.t("admin.status")}</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list items as item>
                            <tr <#if !item.isActive>class="adm-row--off"</#if>>
                                <td class="adm-num">${item.orderIndex?c}</td>
                                <td>${f.label(item.itemType)}</td>
                                <td class="adm-title">${item.title}</td>
                                <td><#if item.isMandatory>${c.t("admin.yes")}<#else>${c.t("admin.no")}</#if></td>
                                <td><#if item.videoUrl?has_content>${c.t("admin.items.hasVideo")}<#else>—</#if></td>
                                <td>
                                    <@af.translationLinks statuses=translationStatuses[item.id?c] baseUrl="/admin/items/${item.id?c}/translations/"/>
                                </td>
                                <td>
                                    <#if item.isActive>
                                        <span class="adm-badge adm-badge--on">${c.t("admin.enabled")}</span>
                                    <#else>
                                        <span class="adm-badge adm-badge--off">${c.t("admin.disabled")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="adm-actions">
                                        <a href="/admin/items/${item.id?c}/edit" class="btn btn-secondary adm-btn">${c.t("admin.edit")}</a>
                                        <#if item.itemType == "CONTROL">
                                            <a href="/admin/items/${item.id?c}/questions" class="btn btn-secondary adm-btn">${c.t("admin.quiz.button")}</a>
                                        </#if>
                                        <form method="post" action="/admin/items/${item.id?c}/toggle">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <button type="submit" class="btn adm-btn <#if item.isActive>btn-secondary</#if>">
                                                <#if item.isActive>${c.t("admin.disable")}<#else>${c.t("admin.enable")}</#if>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card adm-empty">${c.t("admin.items.empty")}</div>
            </#if>
        </div>
    </section>
</@l.main>
