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

<#assign crumbs = [
{"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
{"label": course.title, "url": ""}
]>
<#assign secUrl = (course.isPublished)?then("/courses/" + course.id?c, "")>
<#assign secLabel = (course.isPublished)?then(c.t("admin.modules.onSite"), "")>

<@a.admin title=c.t("admin.modules.title")
active="courses"
subtitle=course.title
crumbs=crumbs
topActionUrl="#addModule"
topActionLabel=c.t("admin.modules.addShort")
topActionIcon="bi-plus-lg"
secondaryActionUrl=secUrl
secondaryActionLabel=secLabel
secondaryActionIcon="bi-box-arrow-up-right"
secondaryActionBlank=true>

    <#if moduleMessage??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${moduleMessage}</span>
        </div>
    </#if>

    <div class="d-flex flex-wrap align-items-center gap-2 mb-3">
        <span class="fw-bold small text-secondary">${c.t("admin.modules.courseTranslation")}</span>
        <#list languages as lang>
            <#assign status = courseTranslationStatuses[lang.code].name()>
            <#assign dotClass = (status == "READY")?then("dot-status--success", (status == "PARTIAL")?then("dot-status--warning", ""))>
            <a href="/admin/courses/${course.id?c}/translations/${lang.code}"
               class="tag text-decoration-none"
               data-bs-toggle="tooltip"
               data-bs-title="${c.t("admin.translation.linkTitle", lang.label)}">
                <span class="dot-status ${dotClass}">${lang.code?upper_case} · ${c.t("admin.translation.status." + status)}</span>
            </a>
        </#list>
    </div>

    <#if modules?has_content>
        <div class="struct-list mb-4">
            <#list modules as module>
                <div class="struct-row<#if !module.isActive> is-inactive</#if>">
                    <div class="struct-row__order">
                        <#if !module?is_first>
                            <form method="post" action="/admin/modules/${module.id?c}/move">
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
                        <#if !module?is_last>
                            <form method="post" action="/admin/modules/${module.id?c}/move">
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
                    <span class="num-pill">${module.orderIndex?c}</span>

                    <div class="struct-row__title">
                        <a href="/admin/modules/${module.id?c}/items" class="struct-row__link">${module.title}</a>
                        <#if module.goal?has_content>
                            <small>${module.goal?truncate(160)}</small>
                        <#else>
                            <small class="fst-italic">${c.t("admin.modules.goalEmpty")}</small>
                        </#if>

                        <div class="struct-row__meta d-flex flex-wrap gap-2 mt-2">
                            <span class="tag">
                                <i class="bi bi-collection"></i> ${c.t("admin.modules.col.items")}: ${module.items?size}
                            </span>
                            <#list languages as lang>
                                <#assign modStatus = translationStatuses[module.id?c][lang.code].name()>
                                <#assign modDot = (modStatus == "READY")?then("dot-status--success", (modStatus == "PARTIAL")?then("dot-status--warning", ""))>
                                <a href="/admin/modules/${module.id?c}/translations/${lang.code}"
                                   class="tag text-decoration-none"
                                   data-bs-toggle="tooltip"
                                   data-bs-title="${c.t("admin.translation.linkTitle", lang.label)}">
                                    <span class="dot-status ${modDot}">${lang.code?upper_case} · ${c.t("admin.translation.status." + modStatus)}</span>
                                </a>
                            </#list>
                        </div>
                    </div>

                    <div>
                        <form method="post" action="/admin/modules/${module.id?c}/toggle" class="state-switch form-check form-switch">
                            <#if _csrf??>
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            </#if>
                            <input class="form-check-input"
                                   type="checkbox"
                                   role="switch"
                                   id="mod-toggle-${module.id?c}"
                                   <#if module.isActive>checked</#if>
                                   onchange="this.style.pointerEvents='none'; this.form.submit();"
                                   aria-label="${c.t("admin.status")}">
                            <label class="form-check-label" for="mod-toggle-${module.id?c}">
                                <#if module.isActive>${c.t("admin.enabled")}<#else>${c.t("admin.disabled")}</#if>
                            </label>
                        </form>
                    </div>

                    <div class="row-actions">
                        <a href="/admin/modules/${module.id?c}/edit"
                           class="icon-btn"
                           data-bs-toggle="tooltip"
                           data-bs-title="${c.t("admin.edit")}"
                           aria-label="${c.t("admin.edit")}">
                            <i class="bi bi-pencil"></i>
                        </a>
                        <a href="/admin/modules/${module.id?c}/items" class="btn btn-sm btn-outline-primary">
                            ${c.t("admin.modules.items")}
                        </a>
                    </div>
                </div>
            </#list>
        </div>
    <#else>
        <div class="be-empty mb-4">
            <div class="be-empty__icon"><i class="bi bi-diagram-3"></i></div>
            <h2 class="h4">${c.t("admin.modules.empty")}</h2>
        </div>
    </#if>

    <section class="form-section" id="addModule">
        <h2 class="form-section__title">${c.t("admin.modules.add")}</h2>
        <form class="row g-3 mt-1" method="post" action="/admin/courses/${course.id?c}/modules" novalidate>
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>

            <div class="col-md-8">
                <label class="form-label req" for="newTitle">${c.t("admin.title")}</label>
                <input type="text"
                       class="form-control<#if isFieldInvalid("moduleForm.title")> is-invalid</#if>"
                       id="newTitle"
                       name="title"
                       maxlength="255"
                       value="${moduleForm.title!''}">
                <@fieldErrors "moduleForm.title"/>
                <div class="char-count" data-count-for="newTitle"></div>
            </div>

            <div class="col-md-4">
                <label class="form-label req" for="newOrder">${c.t("admin.orderIndex")}</label>
                <input type="number"
                       class="form-control<#if isFieldInvalid("moduleForm.orderIndex")> is-invalid</#if>"
                       id="newOrder"
                       name="orderIndex"
                       min="1"
                       value="<#if moduleForm.orderIndex??>${moduleForm.orderIndex?c}</#if>">
                <@fieldErrors "moduleForm.orderIndex"/>
            </div>

            <div class="col-12">
                <label class="form-label" for="newGoal">${c.t("admin.modules.goal")}</label>
                <textarea class="form-control" id="newGoal" name="goal" rows="3">${moduleForm.goal!''}</textarea>
                <div class="form-text">${c.t("admin.modules.goalHint")}</div>
            </div>

            <div class="col-12">
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-plus-lg me-1"></i> ${c.t("admin.modules.add")}
                </button>
            </div>
        </form>
    </section>

</@a.admin>