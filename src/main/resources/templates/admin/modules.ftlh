<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title=c.t("admin.modules.title")>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <section class="section">
        <div class="wrap">
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">${c.t("admin.menu.courses")}</a> / ${course.title}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.modules.title")}</h1>
                    <p class="muted">${course.title}</p>
                    <div class="adm-course-langs">
                        <span class="adm-sub">${c.t("admin.modules.courseTranslation")}</span>
                        <@af.translationLinks statuses=courseTranslationStatuses baseUrl="/admin/courses/${course.id?c}/translations/"/>
                    </div>
                </div>
                <#if course.isPublished>
                    <a href="/courses/${course.id?c}" class="btn btn-secondary sm" target="_blank">${c.t("admin.modules.onSite")}</a>
                </#if>
            </div>

            <#if moduleMessage??>
                <div class="alert alert--success adm-alert">${moduleMessage}</div>
            </#if>

            <#if modules?has_content>
                <div class="card adm-table-wrap">
                    <table class="adm-table">
                        <thead>
                        <tr>
                            <th>№</th>
                            <th>${c.t("admin.modules.col.module")}</th>
                            <th>${c.t("admin.modules.col.items")}</th>
                            <th>${c.t("admin.translation")}</th>
                            <th>${c.t("admin.status")}</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list modules as module>
                            <tr <#if !module.isActive>class="adm-row--off"</#if>>
                                <td class="adm-num">${module.orderIndex?c}</td>
                                <td>
                                    <div class="adm-title">${module.title}</div>
                                    <#if module.goal?has_content>
                                        <div class="adm-sub">${module.goal?truncate(160)}</div>
                                    </#if>
                                </td>
                                <td>${module.items?size}</td>
                                <td>
                                    <@af.translationLinks statuses=translationStatuses[module.id?c] baseUrl="/admin/modules/${module.id?c}/translations/"/>
                                </td>
                                <td>
                                    <#if module.isActive>
                                        <span class="adm-badge adm-badge--on">${c.t("admin.enabled")}</span>
                                    <#else>
                                        <span class="adm-badge adm-badge--off">${c.t("admin.disabled")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="adm-actions">
                                        <a href="/admin/modules/${module.id?c}/edit" class="btn btn-secondary adm-btn">${c.t("admin.edit")}</a>
                                        <a href="/admin/modules/${module.id?c}/items" class="btn btn-secondary adm-btn">${c.t("admin.modules.items")}</a>
                                        <form method="post" action="/admin/modules/${module.id?c}/toggle">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <button type="submit" class="btn adm-btn <#if module.isActive>btn-secondary</#if>">
                                                <#if module.isActive>${c.t("admin.disable")}<#else>${c.t("admin.enable")}</#if>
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
                <div class="card adm-empty">${c.t("admin.modules.empty")}</div>
            </#if>

            <form method="post" action="/admin/courses/${course.id?c}/modules" class="card adm-form">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <h2>${c.t("admin.modules.add")}</h2>

                <div class="adm-form__grid">
                    <label class="field">
                        ${c.t("admin.title")}
                        <input class="input" type="text" name="title" maxlength="255" value="${moduleForm.title!''}">
                        <@af.errors "moduleForm.title"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.orderIndex")}
                        <input class="input" type="number" name="orderIndex" min="1"
                               value="<#if moduleForm.orderIndex??>${moduleForm.orderIndex?c}</#if>">
                        <@af.errors "moduleForm.orderIndex"/>
                    </label>

                    <label class="field adm-form__full">
                        ${c.t("admin.modules.goal")}
                        <textarea class="input" name="goal" rows="3">${moduleForm.goal!''}</textarea>
                        <span class="adm-hint">${c.t("admin.modules.goalHint")}</span>
                    </label>
                </div>

                <button type="submit" class="btn btn--primary">${c.t("admin.modules.add")}</button>
            </form>
        </div>
    </section>
</@l.main>
