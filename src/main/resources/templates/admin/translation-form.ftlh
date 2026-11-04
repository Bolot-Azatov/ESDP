<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<#macro original value>
    <#if value?has_content>
        <details class="adm-original">
            <summary>${c.t("admin.translation.original")}</summary>
            <div class="adm-original__text">${value}</div>
        </details>
    <#else>
        <span class="adm-hint">${c.t("admin.translation.originalEmpty")}</span>
    </#if>
</#macro>

<#macro textArea name label base>
    <label class="field adm-form__full">
        ${c.t(label)}
        <textarea class="input" name="${name}" rows="4">${translationForm[name]!''}</textarea>
        <@original value=base/>
    </label>
</#macro>

<#if kind == "course">
    <#assign baseUrl = "/admin/courses/" + course.id?c + "/translations/">
    <#assign originalTitle = course.title>
<#elseif kind == "module">
    <#assign baseUrl = "/admin/modules/" + module.id?c + "/translations/">
    <#assign originalTitle = module.title>
<#else>
    <#assign baseUrl = "/admin/items/" + item.id?c + "/translations/">
    <#assign originalTitle = item.title>
</#if>
<#assign heading = c.t("admin.translation.heading." + kind)>

<@l.main title=heading>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">
    <section class="section">
        <div class="wrap">
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">${c.t("admin.menu.courses")}</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                <#if kind == "item">
                    <a href="/admin/modules/${module.id?c}/items">${module.title}</a> /
                    ${item.title} /
                <#elseif kind == "module">
                    ${module.title} /
                </#if>
                ${language.label}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${heading}: ${language.label}</h1>
                    <p class="muted">${originalTitle}</p>
                </div>
            </div>

            <@af.versionTabs current=language.code editUrl=editUrl translationsUrl=baseUrl statuses=statuses kind=kind/>

            <div class="card adm-note">
                ${c.t("admin.translation.note.partial")}
            </div>

            <form method="post" action="${action}" class="card">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <div class="adm-form__grid">
                    <label class="field adm-form__full">
                        ${c.t("admin.title")}
                        <input class="input" type="text" name="title" maxlength="255" value="${translationForm.title!''}">
                        <@af.errors "translationForm.title"/>
                        <@original value=originalTitle/>
                    </label>

                    <#if kind == "course">
                        <label class="field adm-form__full">
                            ${c.t("admin.description")}
                            <textarea class="input" name="description" rows="8" data-format>${translationForm.description!''}</textarea>
                            <@original value=course.description!''/>
                        </label>

                        <div class="adm-form__full">
                            <h2>${c.t("admin.courseForm.page")}</h2>
                            <p class="adm-hint">${c.t("admin.courseForm.pageHint")}</p>
                        </div>

                        <@textArea name="audience" label="admin.courseForm.audience" base=course.audience!''/>
                        <@textArea name="problems" label="admin.courseForm.problems" base=course.problems!''/>
                        <@textArea name="results" label="admin.courseForm.results" base=course.results!''/>

                        <label class="field">
                            ${c.t("admin.courseForm.format")}
                            <input class="input" type="text" name="formatInfo" maxlength="255" value="${translationForm.formatInfo!''}">
                            <@af.errors "translationForm.formatInfo"/>
                            <@original value=course.formatInfo!''/>
                        </label>

                        <label class="field">
                            ${c.t("admin.courseForm.duration")}
                            <input class="input" type="text" name="durationInfo" maxlength="255" value="${translationForm.durationInfo!''}">
                            <@af.errors "translationForm.durationInfo"/>
                            <@original value=course.durationInfo!''/>
                        </label>

                        <@textArea name="materialsInfo" label="admin.courseForm.materials" base=course.materialsInfo!''/>
                        <@textArea name="curatorInfo" label="admin.courseForm.curator" base=course.curatorInfo!''/>
                        <@textArea name="certificateRules" label="admin.courseForm.certificate" base=course.certificateRules!''/>
                    <#elseif kind == "module">
                        <label class="field adm-form__full">
                            ${c.t("admin.modules.goal")}
                            <textarea class="input" name="goal" rows="3">${translationForm.goal!''}</textarea>
                            <@original value=module.goal!''/>
                        </label>
                    <#else>
                        <label class="field adm-form__full">
                            ${c.t("admin.videoUrl")}
                            <input class="input" type="text" name="videoUrl" maxlength="255" value="${translationForm.videoUrl!''}"
                                   placeholder="https://www.youtube.com/embed/...">
                            <span class="adm-hint">${c.t("admin.translation.videoHint")}</span>
                            <@af.errors "translationForm.videoUrl"/>
                            <@original value=item.videoUrl!''/>
                        </label>

                        <label class="field adm-form__full">
                            ${c.t("admin.content")}
                            <textarea class="input" name="content" rows="10" data-format>${translationForm.content!''}</textarea>
                            <@original value=item.content!''/>
                        </label>

                        <label class="field adm-form__full">
                            ${c.t("admin.pdf")}
                            <input class="input" type="text" name="attachmentUrl" maxlength="255"
                                   value="${translationForm.attachmentUrl!''}" placeholder="test-ky.pdf">
                            <span class="adm-hint">${c.t("admin.translation.pdfHint")}</span>
                            <@af.errors "translationForm.attachmentUrl"/>
                            <@original value=item.attachmentUrl!''/>
                        </label>
                    </#if>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary">${c.t("admin.translation.save")}</button>
                    <a href="${backUrl}" class="btn btn-secondary">${c.t("admin.cancel")}</a>
                </div>
            </form>

            <form method="post" action="${action}/delete" class="adm-form__delete">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <button type="submit" class="btn btn-secondary adm-btn">${c.t("admin.translation.delete")}</button>
            </form>
        </div>
    </section>
    <@af.formatToolbar/>
</@l.main>
