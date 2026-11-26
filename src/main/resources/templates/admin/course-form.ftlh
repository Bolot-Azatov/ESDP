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

<#if courseId??>
    <#assign pageTitle = c.t("admin.courseForm.editTitle")>
    <#assign formAction = "/admin/courses/" + courseId?c>
    <#assign crumbs = [
    {"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
    {"label": (courseForm.title?has_content)?then(courseForm.title, pageTitle), "url": ""}
    ]>
    <#assign topUrl = "/admin/courses/" + courseId?c + "/modules">
    <#assign topLabel = c.t("admin.courses.modules")>
    <#assign topIcon = "bi-diagram-3">
<#else>
    <#assign pageTitle = c.t("admin.courseForm.newTitle")>
    <#assign formAction = "/admin/courses">
    <#assign crumbs = [
    {"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
    {"label": pageTitle, "url": ""}
    ]>
    <#assign topUrl = "/admin/courses">
    <#assign topLabel = c.t("admin.menu.courses")>
    <#assign topIcon = "bi-arrow-left">
</#if>

<@a.admin title=pageTitle
active="courses"
crumbs=crumbs
topActionUrl=topUrl
topActionLabel=topLabel
topActionIcon=topIcon
css=["content.css"]
js=["unsaved-guard.js"]>

    <form enctype="multipart/form-data" method="post" action="${formAction}" data-dirty-form novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <#if versionMessage??>
            <div class="be-alert be-alert--success mb-3">
                <i class="bi bi-check-circle"></i>
                <span>${versionMessage}</span>
            </div>
        </#if>

        <@spring.bind "courseForm"/>
        <#if spring.status.errorMessages?has_content>
            <div class="be-alert be-alert--error mb-3">
                <i class="bi bi-exclamation-circle"></i>
                <div>
                    <#list spring.status.errorMessages as error>
                        <div>${error}</div>
                    </#list>
                </div>
            </div>
        </#if>

        <#if courseId??>
            <div class="d-flex flex-wrap align-items-center gap-3 mb-3">
                <nav class="lang-tabs" aria-label="${c.t("admin.translation")}">
                    <a href="/admin/courses/${courseId?c}/edit" class="active">RU · ${c.t("admin.version.base")}</a>
                    <#list languages as lang>
                        <#assign status = courseTranslationStatuses[lang.code].name()>
                        <#assign dotClass = (status == "READY")?then("dot-status--success", (status == "PARTIAL")?then("dot-status--warning", ""))>
                        <a href="/admin/courses/${courseId?c}/translations/${lang.code}"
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
                            — ${c.t("admin.version.legend.course." + status)}
                        </div>
                    </#list>
                </div>
            </div>
        </#if>

        <div class="be-alert be-alert--info mb-3">
            <i class="bi bi-translate"></i>
            <span>
                ${c.t("admin.base.note")}
                <#if !courseId??> ${c.t("admin.base.afterSave")}</#if>
            </span>
        </div>

        <div class="row g-3">
            <div class="col-xxl-8">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.main")}</h2>
                    <p class="form-section__sub">${c.t("admin.courseForm.mainSub")}</p>

                    <div class="row g-3">
                        <div class="col-12">
                            <label class="form-label req" for="title">${c.t("admin.courseForm.title")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("courseForm.title")> is-invalid</#if>"
                                   id="title"
                                   name="title"
                                   value="${(courseForm.title)!''}"
                                   maxlength="255">
                            <@fieldErrors "courseForm.title"/>
                            <div class="char-count" data-count-for="title"></div>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label req" for="categoryId">${c.t("admin.courseForm.category")}</label>
                            <select class="form-select<#if isFieldInvalid("courseForm.categoryId")> is-invalid</#if>"
                                    id="categoryId"
                                    name="categoryId">
                                <option value="">${c.t("admin.courseForm.categoryPlaceholder")}</option>
                                <#list categories as category>
                                    <option value="${category.id?c}"
                                            <#if courseForm.categoryId?? && courseForm.categoryId == category.id>selected</#if>>
                                        ${category.title}
                                    </option>
                                </#list>
                            </select>
                            <@fieldErrors "courseForm.categoryId"/>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="description">${c.t("admin.description")}</label>
                            <div class="md-editor"
                                 data-md
                                 data-preview-url="/admin/markdown/preview"
                                    <#if _csrf??>
                                        data-csrf-name="${_csrf.parameterName}"
                                        data-csrf-token="${_csrf.token}"
                                    </#if>
                                 data-empty-text="${c.t("admin.fmt.previewEmpty")}"
                                 data-error-text="${c.t("admin.fmt.previewError")}">
                                <div class="md-toolbar" role="toolbar" aria-label="${c.t("admin.description")}">
                                    <button type="button" data-md-cmd="bold" data-sample="${c.t("admin.fmt.boldSample")}" title="${c.t("admin.fmt.boldTitle")}"><i class="bi bi-type-bold"></i></button>
                                    <button type="button" data-md-cmd="italic" data-sample="${c.t("admin.fmt.italicSample")}" title="${c.t("admin.fmt.italicTitle")}"><i class="bi bi-type-italic"></i></button>
                                    <span class="sep"></span>
                                    <button type="button" data-md-cmd="heading" data-sample="${c.t("admin.fmt.headingSample")}" title="${c.t("admin.fmt.heading")}"><i class="bi bi-type-h2"></i></button>
                                    <button type="button" data-md-cmd="list" data-sample="${c.t("admin.fmt.listSample")}" title="${c.t("admin.fmt.list")}"><i class="bi bi-list-ul"></i></button>
                                    <button type="button" data-md-cmd="quote" data-sample="${c.t("admin.md.quoteSample")}" title="${c.t("admin.md.quoteTitle")}"><i class="bi bi-blockquote-left"></i></button>
                                    <button type="button" data-md-cmd="link" data-sample="${c.t("admin.fmt.linkSample")}" title="${c.t("admin.fmt.link")}"><i class="bi bi-link-45deg"></i></button>
                                    <nav class="nav be-pills" role="tablist">
                                        <button type="button" class="nav-link active" data-md-tab="write">${c.t("admin.md.write")}</button>
                                        <button type="button" class="nav-link" data-md-tab="preview">${c.t("admin.fmt.preview")}</button>
                                    </nav>
                                </div>
                                <textarea class="form-control<#if isFieldInvalid("courseForm.description")> is-invalid</#if>"
                                          id="description"
                                          name="description"
                                          rows="6">${(courseForm.description)!''}</textarea>
                                <div class="md-preview d-none content" aria-live="polite"></div>
                            </div>
                            <@fieldErrors "courseForm.description"/>
                            <div class="form-text">${c.t("admin.fmt.hint")}</div>
                        </div>

                        <div class="col-6 col-md-3">
                            <label class="form-label req" for="price">${c.t("admin.courses.col.price")}</label>
                            <input type="number"
                                   class="form-control<#if isFieldInvalid("courseForm.price")> is-invalid</#if>"
                                   id="price"
                                   name="price"
                                   step="0.01"
                                   min="0"
                                   value="<#if courseForm.price??>${courseForm.price?c}</#if>">
                            <@fieldErrors "courseForm.price"/>
                        </div>

                        <div class="col-6 col-md-3">
                            <label class="form-label req" for="currency">${c.t("admin.courseForm.currency")}</label>
                            <select class="form-select<#if isFieldInvalid("courseForm.currency")> is-invalid</#if>"
                                    id="currency"
                                    name="currency">
                                <#list currencies as currency>
                                    <option value="${currency}" <#if (courseForm.currency!'') == currency>selected</#if>>${currency}</option>
                                </#list>
                            </select>
                            <@fieldErrors "courseForm.currency"/>
                        </div>

                        <div class="col-6 col-md-3">
                            <label class="form-label req" for="accessDurationDays">${c.t("admin.courseForm.access")}</label>
                            <input type="number"
                                   class="form-control<#if isFieldInvalid("courseForm.accessDurationDays")> is-invalid</#if>"
                                   id="accessDurationDays"
                                   name="accessDurationDays"
                                   min="1"
                                   value="<#if courseForm.accessDurationDays??>${courseForm.accessDurationDays?c}</#if>">
                            <@fieldErrors "courseForm.accessDurationDays"/>
                        </div>

                        <div class="col-6 col-md-3">
                            <label class="form-label" for="sortOrder">${c.t("admin.courseForm.sortOrder")}</label>
                            <input type="number"
                                   class="form-control<#if isFieldInvalid("courseForm.sortOrder")> is-invalid</#if>"
                                   id="sortOrder"
                                   name="sortOrder"
                                   min="0"
                                   value="<#if courseForm.sortOrder??>${courseForm.sortOrder?c}</#if>">
                            <@fieldErrors "courseForm.sortOrder"/>
                        </div>
                    </div>
                </section>

                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.page")}</h2>
                    <p class="form-section__sub">${c.t("admin.courseForm.pageHint")}</p>

                    <div class="row g-3">
                        <div class="col-md-6">
                            <label class="form-label" for="audience">${c.t("admin.courseForm.audience")}</label>
                            <textarea class="form-control<#if isFieldInvalid("courseForm.audience")> is-invalid</#if>"
                                      id="audience"
                                      name="audience"
                                      rows="3">${(courseForm.audience)!''}</textarea>
                            <@fieldErrors "courseForm.audience"/>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label" for="problems">${c.t("admin.courseForm.problems")}</label>
                            <textarea class="form-control<#if isFieldInvalid("courseForm.problems")> is-invalid</#if>"
                                      id="problems"
                                      name="problems"
                                      rows="3">${(courseForm.problems)!''}</textarea>
                            <@fieldErrors "courseForm.problems"/>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="results">${c.t("admin.courseForm.results")}</label>
                            <textarea class="form-control<#if isFieldInvalid("courseForm.results")> is-invalid</#if>"
                                      id="results"
                                      name="results"
                                      rows="3">${(courseForm.results)!''}</textarea>
                            <@fieldErrors "courseForm.results"/>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label" for="formatInfo">${c.t("admin.courseForm.format")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("courseForm.formatInfo")> is-invalid</#if>"
                                   id="formatInfo"
                                   name="formatInfo"
                                   maxlength="255"
                                   value="${(courseForm.formatInfo)!''}"
                                   placeholder="${c.t("admin.courseForm.formatPlaceholder")}">
                            <@fieldErrors "courseForm.formatInfo"/>
                            <div class="char-count" data-count-for="formatInfo"></div>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label" for="durationInfo">${c.t("admin.courseForm.duration")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("courseForm.durationInfo")> is-invalid</#if>"
                                   id="durationInfo"
                                   name="durationInfo"
                                   maxlength="255"
                                   value="${(courseForm.durationInfo)!''}"
                                   placeholder="${c.t("admin.courseForm.durationPlaceholder")}">
                            <@fieldErrors "courseForm.durationInfo"/>
                            <div class="char-count" data-count-for="durationInfo"></div>
                        </div>

                        <div class="col-md-4">
                            <label class="form-label" for="materialsInfo">${c.t("admin.courseForm.materials")}</label>
                            <textarea class="form-control<#if isFieldInvalid("courseForm.materialsInfo")> is-invalid</#if>"
                                      id="materialsInfo"
                                      name="materialsInfo"
                                      rows="3">${(courseForm.materialsInfo)!''}</textarea>
                            <@fieldErrors "courseForm.materialsInfo"/>
                        </div>

                        <div class="col-md-4">
                            <label class="form-label" for="curatorInfo">${c.t("admin.courseForm.curator")}</label>
                            <textarea class="form-control<#if isFieldInvalid("courseForm.curatorInfo")> is-invalid</#if>"
                                      id="curatorInfo"
                                      name="curatorInfo"
                                      rows="3">${(courseForm.curatorInfo)!''}</textarea>
                            <@fieldErrors "courseForm.curatorInfo"/>
                        </div>

                        <div class="col-md-4">
                            <label class="form-label" for="certificateRules">${c.t("admin.courseForm.certificate")}</label>
                            <textarea class="form-control<#if isFieldInvalid("courseForm.certificateRules")> is-invalid</#if>"
                                      id="certificateRules"
                                      name="certificateRules"
                                      rows="3">${(courseForm.certificateRules)!''}</textarea>
                            <@fieldErrors "courseForm.certificateRules"/>
                        </div>
                    </div>
                </section>
            </div>

            <div class="col-xxl-4">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.publishSection")}</h2>
                    <div class="form-check form-switch mt-2">
                        <input class="form-check-input"
                               type="checkbox"
                               role="switch"
                               id="isPublished"
                               name="isPublished"
                               value="true"
                               <#if (courseForm.isPublished)!false>checked</#if>>
                        <label class="form-check-label fw-bold" for="isPublished">
                            ${c.t("admin.courseForm.published")}
                        </label>
                    </div>
                    <#if courseId?? && ((courseForm.isPublished)!false)>
                        <a href="/courses/${courseId?c}" target="_blank" rel="noopener" class="btn btn-sm btn-outline-primary mt-3">
                            <i class="bi bi-box-arrow-up-right me-1"></i> ${c.t("admin.modules.onSite")}
                        </a>
                    </#if>
                </section>

                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.coverSection")}</h2>
                    <p class="form-section__sub">${c.t("admin.courseForm.coverHint")}</p>

                    <div class="cover-preview mb-3" data-cover-preview>
                        <#if (courseForm.coverUrl)?has_content>
                            <img src="${courseForm.coverUrl}" alt="${(courseForm.title)!''}">
                        <#else>
                            <i class="bi bi-laptop"></i>
                        </#if>
                    </div>

                    <div class="mb-3">
                        <label class="form-label" for="coverUrl">${c.t("admin.courseForm.cover")}</label>
                        <input type="text"
                               class="form-control<#if isFieldInvalid("courseForm.coverUrl")> is-invalid</#if>"
                               id="coverUrl"
                               name="coverUrl"
                               maxlength="255"
                               value="${(courseForm.coverUrl)!''}"
                               placeholder="/images/covers/course1.jpg">
                        <@fieldErrors "courseForm.coverUrl"/>
                        <div class="char-count" data-count-for="coverUrl"></div>
                    </div>

                    <div>
                        <label class="form-label" for="coverFile">${c.t("admin.courseForm.coverFile")}</label>
                        <input class="form-control"
                               type="file"
                               id="coverFile"
                               name="coverFile"
                               accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp">
                        <div class="form-text">${c.t("admin.upload.keepExisting")}</div>
                    </div>
                </section>
            </div>
        </div>

        <div class="save-bar">
            <span class="save-bar__note" data-dirty-note data-dirty-text="${c.t("admin.saveBar.dirty")}">
                <i class="bi bi-check2-circle"></i> ${c.t("admin.saveBar.clean")}
            </span>
            <a href="/admin/courses" class="btn btn-outline-primary">${c.t("admin.cancel")}</a>
            <button type="submit" class="btn btn-primary">
                <i class="bi bi-check-lg me-1"></i> ${c.t("admin.save")}
            </button>
        </div>
    </form>

</@a.admin>