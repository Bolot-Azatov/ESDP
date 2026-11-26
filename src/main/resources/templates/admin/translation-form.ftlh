<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>

<#macro fieldErrors path>
    <@spring.bind path/>
    <#list spring.status.errorMessages as error>
        <div class="invalid-feedback d-block">${error}</div>
    </#list>
</#macro>

<#function isFieldInvalid path>
    <@spring.bind path/>
    <#return spring.status.error>
</#function>

<#macro fieldStatus baseVal transVal>
    <#if baseVal?has_content>
        <#if transVal?has_content>
            <span class="dot-status dot-status--success small">${c.t("admin.translation.fieldDone")}</span>
        <#else>
            <span class="dot-status dot-status--warning small">${c.t("admin.translation.fieldTodo")}</span>
        </#if>
    </#if>
</#macro>

<#macro originalBlock baseVal htmlKey="">
    <#if baseVal?has_content>
        <details class="mt-2">
            <summary class="small fw-bold text-secondary">${c.t("admin.translation.original")}</summary>
            <#if htmlKey?has_content && originalHtml?? && (originalHtml[htmlKey]!'')?has_content>
                <div class="source-text content mt-2" style="white-space: normal;">${originalHtml[htmlKey]?no_esc}</div>
            <#else>
                <div class="source-text mt-2">${baseVal}</div>
            </#if>
        </details>
    <#else>
        <div class="form-text">${c.t("admin.translation.originalEmpty")}</div>
    </#if>
</#macro>

<#macro textAreaField name label baseVal richHeight=0>
    <#assign transVal = (translationForm[name]!'')>
    <#assign htmlFieldKey = (richHeight gt 0)?then(name, "")>
    <div class="col-12">
        <div class="d-flex justify-content-between gap-2">
            <label class="form-label" for="t_${name}">${c.t(label)}</label>
            <@fieldStatus baseVal=baseVal transVal=transVal/>
        </div>
        <textarea class="form-control<#if isFieldInvalid("translationForm." + name)> is-invalid</#if>"
                  id="t_${name}"
                  name="${name}"
                  <#if richHeight gt 0>data-rich-editor="${richHeight?c}"</#if>
                  rows="4">${transVal}</textarea>
        <@fieldErrors "translationForm." + name/>
        <@originalBlock baseVal=baseVal htmlKey=htmlFieldKey/>
    </div>
</#macro>

<#if kind == "course">
    <#assign baseUrl = "/admin/courses/" + course.id?c + "/translations/">
    <#assign baseObj = course>
    <#assign originalTitle = course.title>
    <#assign progressFields = ["title", "description", "audience", "problems", "results", "formatInfo", "durationInfo", "materialsInfo", "curatorInfo", "certificateRules"]>
    <#assign crumbs = [
    {"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
    {"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
    {"label": language.label, "url": ""}
    ]>
<#elseif kind == "module">
    <#assign baseUrl = "/admin/modules/" + module.id?c + "/translations/">
    <#assign baseObj = module>
    <#assign originalTitle = module.title>
    <#assign progressFields = ["title", "goal"]>
    <#assign crumbs = [
    {"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
    {"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
    {"label": module.title, "url": "/admin/modules/" + module.id?c + "/edit"},
    {"label": language.label, "url": ""}
    ]>
<#else>
    <#assign baseUrl = "/admin/items/" + item.id?c + "/translations/">
    <#assign baseObj = item>
    <#assign originalTitle = item.title>
    <#assign progressFields = ["title", "content", "videoUrl", "attachmentUrl"]>
    <#assign crumbs = [
    {"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
    {"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
    {"label": module.title, "url": "/admin/modules/" + module.id?c + "/items"},
    {"label": item.title, "url": "/admin/items/" + item.id?c + "/edit"},
    {"label": language.label, "url": ""}
    ]>
</#if>

<#assign totalFields = 0>
<#assign filledFields = 0>
<#list progressFields as pf>
    <#assign bv = (baseObj[pf]!'')>
    <#if bv?has_content>
        <#assign totalFields = totalFields + 1>
        <#assign tv = (translationForm[pf]!'')>
        <#if tv?has_content>
            <#assign filledFields = filledFields + 1>
        </#if>
    </#if>
</#list>
<#assign progressPct = (totalFields gt 0)?then((filledFields * 100 / totalFields)?int, 0)>

<#assign heading = c.t("admin.translation.heading." + kind)>

<@a.admin title=heading + ": " + language.label
active="courses"
subtitle=originalTitle
crumbs=crumbs
topActionUrl=backUrl
topActionLabel=c.t("admin.cancel")
topActionIcon="bi-arrow-left"
css=["content.css"]
js=["unsaved-guard.js"]
hasConfirmModal=true
hasRichEditor=(kind != "module")>

    <#if versionMessage??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${versionMessage}</span>
        </div>
    </#if>

    <div class="d-flex flex-wrap align-items-center gap-3 mb-3">
        <nav class="lang-tabs" aria-label="${c.t("admin.translation")}">
            <a href="${editUrl}">RU · ${c.t("admin.version.base")}</a>
            <#list languages as lang>
                <#assign status = statuses[lang.code].name()>
                <#assign dotClass = (status == "READY")?then("dot-status--success", (status == "PARTIAL")?then("dot-status--warning", ""))>
                <a href="${baseUrl}${lang.code}"
                   <#if language.code == lang.code>class="active"</#if>
                   title="${c.t("admin.translation.linkTitle", lang.label)}">
                    ${lang.code?upper_case}
                    <span class="dot-status ${dotClass}">${c.t("admin.translation.status." + status)}</span>
                </a>
            </#list>
        </nav>
        <button type="button" class="link-btn small" data-bs-toggle="collapse" data-bs-target="#legend">
            <i class="bi bi-info-circle me-1"></i>${c.t("admin.version.legendTitle")}
        </button>
    </div>

    <div class="collapse" id="legend">
        <div class="panel panel--soft mb-3 small">
            <#list ["READY", "PARTIAL", "NONE"] as status>
                <#assign dotClass = (status == "READY")?then("dot-status--success", (status == "PARTIAL")?then("dot-status--warning", ""))>
                <div<#if !status?is_last> class="mb-1"</#if>>
                    <span class="dot-status ${dotClass}">${c.t("admin.translation.status." + status)}</span>
                    — ${c.t("admin.version.legend." + kind + "." + status)}
                </div>
            </#list>
        </div>
    </div>

    <div class="be-alert be-alert--info mb-3">
        <i class="bi bi-floppy"></i>
        <span>${c.t("admin.translation.note.partial")}</span>
    </div>

    <#if totalFields gt 0>
        <div class="panel mb-3 d-flex flex-wrap align-items-center gap-3">
            <b>${c.t("admin.translation.progress", filledFields?c, totalFields?c)}</b>
            <div class="be-progress flex-grow-1" style="min-width:160px">
                <span class="be-progress__fill" style="width:${progressPct?c}%"></span>
            </div>
        </div>
    </#if>

    <form method="post" action="${action}" data-dirty-form novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <section class="form-section">
            <div class="row g-3">
                <div class="col-12">
                    <div class="d-flex justify-content-between gap-2">
                        <label class="form-label" for="t_title">${c.t("admin.title")}</label>
                        <@fieldStatus baseVal=(originalTitle!'') transVal=(translationForm.title!'')/>
                    </div>
                    <input class="form-control<#if isFieldInvalid("translationForm.title")> is-invalid</#if>"
                           type="text"
                           id="t_title"
                           name="title"
                           maxlength="255"
                           value="${translationForm.title!''}">
                    <@fieldErrors "translationForm.title"/>
                    <div class="char-count" data-count-for="t_title"></div>
                    <@originalBlock baseVal=(originalTitle!'')/>
                </div>

                <#if kind == "course">
                    <div class="col-12">
                        <div class="d-flex justify-content-between gap-2">
                            <label class="form-label" for="t_description">${c.t("admin.description")}</label>
                            <@fieldStatus baseVal=(course.description!'') transVal=(translationForm.description!'')/>
                        </div>
                        <textarea class="form-control"
                                  id="t_description"
                                  name="description"
                                  data-rich-editor="320"
                                  rows="8">${translationForm.description!''}</textarea>
                        <@originalBlock baseVal=(course.description!'') htmlKey="description"/>
                    </div>

                    <div class="col-12 pt-2">
                        <h2 class="form-section__title">${c.t("admin.courseForm.page")}</h2>
                        <p class="form-section__sub mb-0">${c.t("admin.courseForm.pageHint")}</p>
                    </div>

                    <@textAreaField name="audience" label="admin.courseForm.audience" baseVal=(course.audience!'')/>
                    <@textAreaField name="problems" label="admin.courseForm.problems" baseVal=(course.problems!'')/>
                    <@textAreaField name="results" label="admin.courseForm.results" baseVal=(course.results!'')/>

                    <div class="col-md-6">
                        <div class="d-flex justify-content-between gap-2">
                            <label class="form-label" for="t_formatInfo">${c.t("admin.courseForm.format")}</label>
                            <@fieldStatus baseVal=(course.formatInfo!'') transVal=(translationForm.formatInfo!'')/>
                        </div>
                        <input class="form-control<#if isFieldInvalid("translationForm.formatInfo")> is-invalid</#if>"
                               type="text"
                               id="t_formatInfo"
                               name="formatInfo"
                               maxlength="255"
                               value="${translationForm.formatInfo!''}">
                        <@fieldErrors "translationForm.formatInfo"/>
                        <@originalBlock baseVal=(course.formatInfo!'')/>
                    </div>

                    <div class="col-md-6">
                        <div class="d-flex justify-content-between gap-2">
                            <label class="form-label" for="t_durationInfo">${c.t("admin.courseForm.duration")}</label>
                            <@fieldStatus baseVal=(course.durationInfo!'') transVal=(translationForm.durationInfo!'')/>
                        </div>
                        <input class="form-control<#if isFieldInvalid("translationForm.durationInfo")> is-invalid</#if>"
                               type="text"
                               id="t_durationInfo"
                               name="durationInfo"
                               maxlength="255"
                               value="${translationForm.durationInfo!''}">
                        <@fieldErrors "translationForm.durationInfo"/>
                        <@originalBlock baseVal=(course.durationInfo!'')/>
                    </div>

                    <@textAreaField name="materialsInfo" label="admin.courseForm.materials" baseVal=(course.materialsInfo!'')/>
                    <@textAreaField name="curatorInfo" label="admin.courseForm.curator" baseVal=(course.curatorInfo!'') richHeight=220/>
                    <@textAreaField name="certificateRules" label="admin.courseForm.certificate" baseVal=(course.certificateRules!'') richHeight=220/>

                <#elseif kind == "module">
                    <@textAreaField name="goal" label="admin.modules.goal" baseVal=(module.goal!'')/>

                <#else>
                    <div class="col-12">
                        <div class="d-flex justify-content-between gap-2">
                            <label class="form-label" for="t_videoUrl">${c.t("admin.videoUrl")}</label>
                            <@fieldStatus baseVal=(item.videoUrl!'') transVal=(translationForm.videoUrl!'')/>
                        </div>
                        <input class="form-control<#if isFieldInvalid("translationForm.videoUrl")> is-invalid</#if>"
                               type="text"
                               id="t_videoUrl"
                               name="videoUrl"
                               maxlength="255"
                               value="${translationForm.videoUrl!''}"
                               placeholder="https://www.youtube.com/embed/...">
                        <@fieldErrors "translationForm.videoUrl"/>
                        <div class="form-text">${c.t("admin.translation.videoHint")}</div>
                        <@originalBlock baseVal=(item.videoUrl!'')/>
                    </div>

                    <div class="col-12">
                        <div class="d-flex justify-content-between gap-2">
                            <label class="form-label" for="t_content">${c.t("admin.content")}</label>
                            <@fieldStatus baseVal=(item.content!'') transVal=(translationForm.content!'')/>
                        </div>
                        <textarea class="form-control"
                                  id="t_content"
                                  name="content"
                                  data-rich-editor="380"
                                  rows="10">${translationForm.content!''}</textarea>
                        <@originalBlock baseVal=(item.content!'') htmlKey="content"/>
                    </div>

                    <div class="col-12">
                        <div class="d-flex justify-content-between gap-2">
                            <label class="form-label" for="t_attachmentUrl">${c.t("admin.pdf")}</label>
                            <@fieldStatus baseVal=(item.attachmentUrl!'') transVal=(translationForm.attachmentUrl!'')/>
                        </div>
                        <input class="form-control<#if isFieldInvalid("translationForm.attachmentUrl")> is-invalid</#if>"
                               type="text"
                               id="t_attachmentUrl"
                               name="attachmentUrl"
                               maxlength="255"
                               value="${translationForm.attachmentUrl!''}"
                               placeholder="test-${language.code}.pdf">
                        <@fieldErrors "translationForm.attachmentUrl"/>
                        <div class="form-text">${c.t("admin.translation.pdfHint")}</div>
                        <@originalBlock baseVal=(item.attachmentUrl!'')/>
                    </div>
                </#if>
            </div>
        </section>

        <div class="save-bar">
            <span class="save-bar__note" data-dirty-note data-dirty-text="${c.t("admin.saveBar.dirty")}">
                <i class="bi bi-check2-circle"></i> ${c.t("admin.saveBar.clean")}
            </span>
            <a href="${backUrl}" class="btn btn-outline-primary">${c.t("admin.cancel")}</a>
            <button type="submit" class="btn btn-primary">
                <i class="bi bi-check-lg me-1"></i> ${c.t("admin.translation.save")}
            </button>
        </div>
    </form>

    <section class="form-section danger-zone mt-3">
        <h2 class="form-section__title">${c.t("admin.translation.deleteTitle")}</h2>
        <p class="form-section__sub mb-3">${c.t("admin.translation.deleteText", language.label)}</p>
        <form id="deleteTranslationForm" method="post" action="${action}/delete">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>
            <button type="button"
                    class="btn btn-outline-danger"
                    data-bs-toggle="modal"
                    data-bs-target="#confirmModal"
                    data-confirm-form="deleteTranslationForm"
                    data-confirm-text="${c.t("admin.translation.deleteConfirm", language.label)}"
                    data-confirm-ok="${c.t("admin.translation.delete")}">
                <i class="bi bi-trash me-1"></i> ${c.t("admin.translation.delete")}
            </button>
        </form>
    </section>

</@a.admin>