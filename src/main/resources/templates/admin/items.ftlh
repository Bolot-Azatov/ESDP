<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>

<#assign course = module.course>
<#assign crumbs = [
{"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
{"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
{"label": module.title, "url": ""}
]>
<#assign subText = c.t("admin.items.module", module.orderIndex?c, module.title)>
<#if !module.isActive>
    <#assign subText = subText + " · " + c.t("admin.items.moduleOff")>
</#if>

<#assign typeIcons = {
"INTRODUCTION": "bi-flag",
"THEORY": "bi-book",
"PRACTICE": "bi-pencil-square",
"NEURO_RITUAL": "bi-clock-history",
"NEURO_TRAINING": "bi-grid-3x3",
"DIAGNOSTIC": "bi-clipboard2-pulse",
"MATERIAL_PDF": "bi-file-earmark-pdf",
"CONTROL": "bi-patch-question",
"FEEDBACK": "bi-chat-square-heart",
"COMPLETION": "bi-trophy"
}>

<@a.admin title=c.t("admin.items.title")
active="courses"
subtitle=subText
crumbs=crumbs
topActionUrl="/admin/modules/" + module.id?c + "/items/new"
topActionLabel=c.t("admin.items.newBtn")
topActionIcon="bi-plus-lg">

    <#if itemMessage??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${itemMessage}</span>
        </div>
    </#if>

    <#if items?has_content>
        <div class="struct-list">
            <#list items as item>
                <#assign typeCode = item.itemType.name()>
                <#assign iconClass = typeIcons[typeCode]!"bi-collection">
                <div class="struct-row<#if !item.isActive> is-inactive</#if>">
                    <div class="struct-row__order">
                        <#if !item?is_first>
                            <form method="post" action="/admin/items/${item.id?c}/move">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <input type="hidden" name="direction" value="up"/>
                                <button type="submit" title="${c.t("admin.moveUp")}" aria-label="${c.t("admin.moveUp")}">
                                    <i class="bi bi-chevron-up"></i>
                                </button>
                            </form>
                        <#else>
                            <span class="struct-row__order-empty" aria-hidden="true"></span>
                        </#if>
                        <#if !item?is_last>
                            <form method="post" action="/admin/items/${item.id?c}/move">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <input type="hidden" name="direction" value="down"/>
                                <button type="submit" title="${c.t("admin.moveDown")}" aria-label="${c.t("admin.moveDown")}">
                                    <i class="bi bi-chevron-down"></i>
                                </button>
                            </form>
                        <#else>
                            <span class="struct-row__order-empty" aria-hidden="true"></span>
                        </#if>
                    </div>
                    <span class="type-icon" data-bs-toggle="tooltip" data-bs-title="${f.label(item.itemType)}">
                        <i class="bi ${iconClass}"></i>
                    </span>

                    <div class="struct-row__title">
                        <a href="/admin/items/${item.id?c}/edit" class="struct-row__link">
                            <span class="text-secondary me-1">${item.orderIndex?c}.</span>${item.title}
                        </a>

                        <div class="struct-row__meta d-flex flex-wrap gap-2 mt-2">
                            <span class="tag">${f.label(item.itemType)}</span>

                            <#if item.isMandatory>
                                <span class="tag tag--blue">${c.t("admin.items.col.mandatory")}</span>
                            <#else>
                                <span class="tag">${c.t("admin.items.optional")}</span>
                            </#if>

                            <#if item.videoUrl?has_content>
                                <span class="tag"><i class="bi bi-camera-video"></i> ${c.t("admin.items.col.video")}</span>
                            </#if>

                            <#if item.attachmentUrl?has_content>
                                <span class="tag"><i class="bi bi-file-earmark-pdf"></i> PDF</span>
                            </#if>

                            <#list languages as lang>
                                <#assign itemStatus = translationStatuses[item.id?c][lang.code].name()>
                                <#assign itemDot = (itemStatus == "READY")?then("dot-status--success", (itemStatus == "PARTIAL")?then("dot-status--warning", ""))>
                                <a href="/admin/items/${item.id?c}/translations/${lang.code}"
                                   class="tag text-decoration-none"
                                   data-bs-toggle="tooltip"
                                   data-bs-title="${c.t("admin.translation.linkTitle", lang.label)}">
                                    <span class="dot-status ${itemDot}">${lang.code?upper_case} · ${c.t("admin.translation.status." + itemStatus)}</span>
                                </a>
                            </#list>
                        </div>
                    </div>

                    <div>
                        <form method="post" action="/admin/items/${item.id?c}/toggle" class="state-switch form-check form-switch">
                            <#if _csrf??>
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            </#if>
                            <input class="form-check-input"
                                   type="checkbox"
                                   role="switch"
                                   id="item-toggle-${item.id?c}"
                                   <#if item.isActive>checked</#if>
                                   onchange="this.style.pointerEvents='none'; this.form.submit();"
                                   aria-label="${c.t("admin.status")}">
                            <label class="form-check-label" for="item-toggle-${item.id?c}">
                                <#if item.isActive>${c.t("admin.enabled")}<#else>${c.t("admin.disabled")}</#if>
                            </label>
                        </form>
                    </div>

                    <div class="row-actions">
                        <#if typeCode == "CONTROL">
                            <a href="/admin/items/${item.id?c}/questions" class="btn btn-sm btn-outline-primary">
                                ${c.t("admin.quiz.button")}
                            </a>
                        </#if>
                        <a href="/admin/items/${item.id?c}/edit"
                           class="icon-btn"
                           data-bs-toggle="tooltip"
                           data-bs-title="${c.t("admin.edit")}"
                           aria-label="${c.t("admin.edit")}">
                            <i class="bi bi-pencil"></i>
                        </a>
                    </div>
                </div>
            </#list>
        </div>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-collection"></i></div>
            <h2 class="h4">${c.t("admin.items.empty")}</h2>
            <a href="/admin/modules/${module.id?c}/items/new" class="btn btn-primary mt-2">
                <i class="bi bi-plus-lg me-1"></i> ${c.t("admin.items.newBtn")}
            </a>
        </div>
    </#if>

</@a.admin>