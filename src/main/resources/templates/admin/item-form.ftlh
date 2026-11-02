<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin-form.ftlh" as af>

<#assign isNew = !(item??)>
<#if isNew>
    <#assign pageTitle = c.t("admin.itemForm.newTitle")>
<#else>
    <#assign pageTitle = c.t("admin.itemForm.editTitle")>
</#if>
<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">
    <section class="section">
        <div class="wrap">
            <#assign course = module.course>
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">${c.t("admin.menu.courses")}</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                <a href="/admin/modules/${module.id?c}/items">${module.title}</a> /
                <#if isNew>${c.t("admin.itemForm.newCrumb")}<#else>${item.title}</#if>
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${pageTitle}</h1>
                </div>
            </div>

            <#if isNew>
                <@af.baseNote isNew=true/>
            <#else>
                <@af.versionTabs current="ru" editUrl="/admin/items/${item.id?c}/edit"
                    translationsUrl="/admin/items/${item.id?c}/translations/" statuses=translationStatuses kind="item"/>
                <@af.baseNote/>
            </#if>

            <form method="post"
                  action="<#if isNew>/admin/modules/${module.id?c}/items<#else>/admin/items/${item.id?c}</#if>"
                  class="card">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <div class="adm-form__grid">
                    <label class="field">
                        ${c.t("admin.items.col.type")}
                        <select class="input" name="itemType">
                            <option value="">${c.t("admin.itemForm.typePlaceholder")}</option>
                            <#list itemTypes as type>
                                <option value="${type.name()}"
                                        <#if itemForm.itemType?? && itemForm.itemType == type>selected</#if>>
                                    ${f.label(type)}
                                </option>
                            </#list>
                        </select>
                        <@af.errors "itemForm.itemType"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.orderIndex")}
                        <input class="input" type="number" name="orderIndex" min="1"
                               value="<#if itemForm.orderIndex??>${itemForm.orderIndex?c}</#if>">
                        <span class="adm-hint">${c.t("admin.itemForm.orderHint")}</span>
                        <@af.errors "itemForm.orderIndex"/>
                    </label>

                    <label class="field adm-form__full">
                        ${c.t("admin.title")}
                        <input class="input" type="text" name="title" maxlength="255" value="${itemForm.title!''}">
                        <@af.errors "itemForm.title"/>
                    </label>

                    <label class="field adm-form__full">
                        ${c.t("admin.videoUrl")}
                        <input class="input" type="text" name="videoUrl" maxlength="255" value="${itemForm.videoUrl!''}"
                               placeholder="https://www.youtube.com/embed/...">
                        <span class="adm-hint">${c.t("admin.itemForm.videoHint")}</span>
                        <@af.errors "itemForm.videoUrl"/>
                    </label>

                    <label class="field adm-form__full">
                        ${c.t("admin.content")}
                        <textarea class="input" name="content" rows="10" data-format>${itemForm.content!''}</textarea>
                        <span class="adm-hint">${c.t("admin.itemForm.contentHint")}</span>
                        <span class="adm-hint" data-hint-for="DIAGNOSTIC" hidden>${c.t("admin.itemForm.diagnosticHint")}</span>
                    </label>

                    <label class="field adm-form__full">
                        ${c.t("admin.pdf")}
                        <input class="input" type="text" name="attachmentUrl" maxlength="255"
                               value="${itemForm.attachmentUrl!''}" placeholder="test.pdf">
                        <span class="adm-hint">${c.t("admin.itemForm.pdfHint")}</span>
                        <@af.errors "itemForm.attachmentUrl"/>
                    </label>

                    <div class="field adm-form__full">
                        <label class="adm-check">
                            <input type="hidden" name="_isMandatory" value="on">
                            <input type="checkbox" name="isMandatory" value="true"
                                   <#if itemForm.isMandatory!false>checked</#if>>
                            ${c.t("admin.items.col.mandatory")}
                        </label>
                        <span class="adm-hint">${c.t("admin.itemForm.mandatoryHint")}</span>

                        <label class="adm-check">
                            <input type="hidden" name="_isActive" value="on">
                            <input type="checkbox" name="isActive" value="true"
                                   <#if itemForm.isActive!false>checked</#if>>
                            ${c.t("admin.enabled")}
                        </label>
                        <span class="adm-hint">${c.t("admin.itemForm.activeHint")}</span>
                    </div>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary"><#if isNew>${c.t("admin.itemForm.add")}<#else>${c.t("admin.save")}</#if></button>
                    <a href="/admin/modules/${module.id?c}/items" class="btn btn-secondary">${c.t("admin.cancel")}</a>
                </div>
            </form>
        </div>
    </section>
    <@af.formatToolbar/>
</@l.main>
