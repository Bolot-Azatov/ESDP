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

<#assign course = module.course>
<#assign crumbs = [
{"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
{"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
{"label": module.title, "url": ""}
]>

<@a.admin title=c.t("admin.moduleForm.title")
active="courses"
crumbs=crumbs
topActionUrl="/admin/modules/" + module.id?c + "/items"
topActionLabel=c.t("admin.modules.items")
topActionIcon="bi-collection"
js=["unsaved-guard.js"]>

    <form method="post" action="/admin/modules/${module.id?c}" data-dirty-form novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <#if versionMessage??>
            <div class="be-alert be-alert--success mb-3">
                <i class="bi bi-check-circle"></i>
                <span>${versionMessage}</span>
            </div>
        </#if>

        <div class="d-flex flex-wrap align-items-center gap-3 mb-3">
            <nav class="lang-tabs" aria-label="${c.t("admin.translation")}">
                <a href="/admin/modules/${module.id?c}/edit" class="active">RU · ${c.t("admin.version.base")}</a>
                <#list languages as lang>
                    <#assign status = translationStatuses[lang.code].name()>
                    <#assign dotClass = (status == "READY")?then("dot-status--success", (status == "PARTIAL")?then("dot-status--warning", ""))>
                    <a href="/admin/modules/${module.id?c}/translations/${lang.code}"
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
                        — ${c.t("admin.version.legend.module." + status)}
                    </div>
                </#list>
            </div>
        </div>

        <div class="be-alert be-alert--info mb-3">
            <i class="bi bi-translate"></i>
            <span>${c.t("admin.base.note")}</span>
        </div>

        <section class="form-section">
            <div class="row g-3">
                <div class="col-md-8">
                    <label class="form-label req" for="title">${c.t("admin.title")}</label>
                    <input type="text"
                           class="form-control<#if isFieldInvalid("moduleForm.title")> is-invalid</#if>"
                           id="title"
                           name="title"
                           maxlength="255"
                           value="${moduleForm.title!''}">
                    <@fieldErrors "moduleForm.title"/>
                    <div class="char-count" data-count-for="title"></div>
                </div>

                <div class="col-md-4">
                    <label class="form-label req" for="orderIndex">${c.t("admin.orderIndex")}</label>
                    <input type="number"
                           class="form-control<#if isFieldInvalid("moduleForm.orderIndex")> is-invalid</#if>"
                           id="orderIndex"
                           name="orderIndex"
                           min="1"
                           value="<#if moduleForm.orderIndex??>${moduleForm.orderIndex?c}</#if>">
                    <@fieldErrors "moduleForm.orderIndex"/>
                    <div class="form-text">${c.t("admin.moduleForm.orderHint")}</div>
                </div>

                <div class="col-12">
                    <label class="form-label" for="goal">${c.t("admin.modules.goal")}</label>
                    <textarea class="form-control" id="goal" name="goal" rows="4">${moduleForm.goal!''}</textarea>
                    <div class="form-text">${c.t("admin.modules.goalHint")}</div>
                </div>
            </div>
        </section>

        <div class="save-bar">
            <span class="save-bar__note" data-dirty-note data-dirty-text="${c.t("admin.saveBar.dirty")}">
                <i class="bi bi-check2-circle"></i> ${c.t("admin.saveBar.clean")}
            </span>
            <a href="/admin/courses/${course.id?c}/modules" class="btn btn-outline-primary">${c.t("admin.cancel")}</a>
            <button type="submit" class="btn btn-primary">
                <i class="bi bi-check-lg me-1"></i> ${c.t("admin.save")}
            </button>
        </div>
    </form>

</@a.admin>