<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title=c.t("admin.moduleForm.title")>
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
                    <h1 class="h2">${c.t("admin.moduleForm.title")}</h1>
                </div>
            </div>

            <@af.versionTabs current="ru" editUrl="/admin/modules/${module.id?c}/edit"
                translationsUrl="/admin/modules/${module.id?c}/translations/" statuses=translationStatuses kind="module"/>
            <@af.baseNote/>

            <form method="post" action="/admin/modules/${module.id?c}" class="card">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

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
                        <span class="adm-hint">${c.t("admin.moduleForm.orderHint")}</span>
                        <@af.errors "moduleForm.orderIndex"/>
                    </label>

                    <label class="field adm-form__full">
                        ${c.t("admin.modules.goal")}
                        <textarea class="input" name="goal" rows="4">${moduleForm.goal!''}</textarea>
                        <span class="adm-hint">${c.t("admin.modules.goalHint")}</span>
                    </label>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary">${c.t("admin.save")}</button>
                    <a href="/admin/courses/${course.id?c}/modules" class="btn btn-secondary">${c.t("admin.cancel")}</a>
                </div>
            </form>
        </div>
    </section>
</@l.main>
