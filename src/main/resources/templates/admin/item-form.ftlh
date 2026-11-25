<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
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

<#assign isNew = !(item??)>
<#assign course = module.course>
<#if isNew>
    <#assign pageTitle = c.t("admin.itemForm.newTitle")>
    <#assign formAction = "/admin/modules/" + module.id?c + "/items">
    <#assign lastCrumb = c.t("admin.itemForm.newCrumb")>
<#else>
    <#assign pageTitle = c.t("admin.itemForm.editTitle")>
    <#assign formAction = "/admin/items/" + item.id?c>
    <#assign lastCrumb = item.title>
</#if>

<#assign crumbs = [
{"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
{"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
{"label": module.title, "url": "/admin/modules/" + module.id?c + "/items"},
{"label": lastCrumb, "url": ""}
]>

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

<#macro diagOption qi oi text="" score="">
    <li class="diag-option" data-diag-option>
        <input class="form-control diag-option__text" type="text" maxlength="500" data-field="text"
               name="diagnosticQuestions[${qi}].options[${oi}].text" value="${text}"
               placeholder="${c.t("admin.diagnostic.optionText")}" aria-label="${c.t("admin.diagnostic.optionText")}">
        <input class="form-control diag-option__score" type="number" min="0" max="100" step="1" data-field="score"
               name="diagnosticQuestions[${qi}].options[${oi}].score" value="${score}"
               aria-label="${c.t("admin.diagnostic.optionScore")}">
        <span class="diag-option__unit">${c.t("admin.diagnostic.pointsUnit")}</span>
        <button type="button" class="diag-option__delete" data-diag-remove-option
                title="${c.t("admin.diagnostic.deleteOption")}" aria-label="${c.t("admin.diagnostic.deleteOption")}">
            <i class="bi bi-x-lg"></i>
        </button>
    </li>
</#macro>

<#macro diagQuestion qi text="" options=[]>
    <li class="diag-question" data-diag-question>
        <div class="diag-question__head">
            <span class="diag-question__number" data-diag-number></span>
            <span class="tag tag--blue" data-diag-question-max></span>
            <button type="button" class="btn btn-sm btn-outline-danger" data-diag-remove-question>
                ${c.t("admin.diagnostic.deleteQuestion")}
            </button>
        </div>
        <textarea class="form-control" rows="2" maxlength="2000" data-field="question"
                  name="diagnosticQuestions[${qi}].text"
                  placeholder="${c.t("admin.diagnostic.questionPlaceholder")}">${text}</textarea>
        <#if qi != "__q__"><@fieldErrors "itemForm.diagnosticQuestions[${qi}].text"/></#if>
        <ul class="diag-options" data-diag-options>
            <#list options as option>
                <#if option??>
                    <@diagOption qi=qi oi=option?index?c text=option.text!"" score=(option.score??)?then(option.score?c, "")/>
                </#if>
            </#list>
        </ul>
        <p class="diag-question__warning" data-diag-no-options hidden>${c.t("admin.diagnostic.noOptions")}</p>
        <#if qi != "__q__"><@fieldErrors "itemForm.diagnosticQuestions[${qi}].options"/></#if>
        <div>
            <button type="button" class="btn btn-sm btn-outline-primary" data-diag-add-option>
                ${c.t("admin.diagnostic.addOption")}
            </button>
        </div>
    </li>
</#macro>

<@a.admin title=pageTitle
active="courses"
crumbs=crumbs
topActionUrl="/admin/modules/" + module.id?c + "/items"
topActionLabel=c.t("admin.items.title")
topActionIcon="bi-arrow-left"
css=["content.css"]
js=["diagnostic-builder.js", "unsaved-guard.js"]>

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

        <@spring.bind "itemForm"/>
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

        <#if !isNew>
            <div class="d-flex flex-wrap align-items-center gap-3 mb-3">
                <nav class="lang-tabs" aria-label="${c.t("admin.translation")}">
                    <a href="/admin/items/${item.id?c}/edit" class="active">RU · ${c.t("admin.version.base")}</a>
                    <#list languages as lang>
                        <#assign status = translationStatuses[lang.code].name()>
                        <#assign dotClass = (status == "READY")?then("dot-status--success", (status == "PARTIAL")?then("dot-status--warning", ""))>
                        <a href="/admin/items/${item.id?c}/translations/${lang.code}"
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
                            — ${c.t("admin.version.legend.item." + status)}
                        </div>
                    </#list>
                </div>
            </div>
        </#if>

        <div class="be-alert be-alert--info mb-3">
            <i class="bi bi-translate"></i>
            <span>
                ${c.t("admin.base.note")}
                <#if isNew> ${c.t("admin.base.afterSave")}</#if>
            </span>
        </div>

        <div class="row g-3">
            <div class="col-xxl-8">
                <section class="form-section">
                    <h2 class="form-section__title req">${c.t("admin.items.col.type")}</h2>
                    <p class="form-section__sub">${c.t("admin.itemForm.typeSectionHint")}</p>

                    <div class="type-picker" data-type-picker>
                        <#list itemTypes as type>
                            <#assign typeCode = type.name()>
                            <#assign iconClass = typeIcons[typeCode]!"bi-collection">
                            <div>
                                <input type="radio"
                                       name="itemType"
                                       id="t_${typeCode}"
                                       value="${typeCode}"
                                       <#if itemForm.itemType?? && itemForm.itemType == type>checked</#if>>
                                <label for="t_${typeCode}">
                                    <i class="bi ${iconClass}"></i>${f.label(type)}
                                </label>
                            </div>
                        </#list>
                    </div>
                    <@fieldErrors "itemForm.itemType"/>
                </section>

                <section class="form-section">
                    <div class="row g-3">
                        <#if !isNew>
                            <div class="col-12">
                                <label class="form-label" for="moduleId">${c.t("admin.itemForm.module")}</label>
                                <select class="form-select<#if isFieldInvalid("itemForm.moduleId")> is-invalid</#if>"
                                        id="moduleId"
                                        name="moduleId">
                                    <#list modules as m>
                                        <option value="${m.id?c}"
                                                <#if itemForm.moduleId?? && itemForm.moduleId == m.id>selected</#if>>
                                            ${m.orderIndex?c}. ${m.title}
                                        </option>
                                    </#list>
                                </select>
                                <@fieldErrors "itemForm.moduleId"/>
                                <div class="form-text">${c.t("admin.itemForm.moduleHint")}</div>
                            </div>
                        </#if>

                        <div class="col-md-9">
                            <label class="form-label req" for="title">${c.t("admin.title")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("itemForm.title")> is-invalid</#if>"
                                   id="title"
                                   name="title"
                                   maxlength="255"
                                   value="${itemForm.title!''}">
                            <@fieldErrors "itemForm.title"/>
                            <div class="char-count" data-count-for="title"></div>
                        </div>

                        <div class="col-md-3">
                            <label class="form-label req" for="orderIndex">${c.t("admin.orderIndex")}</label>
                            <input type="number"
                                   class="form-control<#if isFieldInvalid("itemForm.orderIndex")> is-invalid</#if>"
                                   id="orderIndex"
                                   name="orderIndex"
                                   min="1"
                                   value="<#if itemForm.orderIndex??>${itemForm.orderIndex?c}</#if>">
                            <@fieldErrors "itemForm.orderIndex"/>
                            <div class="form-text">${c.t("admin.itemForm.orderHint")}</div>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="videoUrl">${c.t("admin.videoUrl")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("itemForm.videoUrl")> is-invalid</#if>"
                                   id="videoUrl"
                                   name="videoUrl"
                                   maxlength="255"
                                   value="${itemForm.videoUrl!''}"
                                   placeholder="https://www.youtube.com/embed/...">
                            <@fieldErrors "itemForm.videoUrl"/>
                            <div class="char-count" data-count-for="videoUrl"></div>
                            <div class="form-text">${c.t("admin.itemForm.videoHint")}</div>
                        </div>

                        <div class="col-12" data-hide-for="DIAGNOSTIC">
                            <label class="form-label" for="content">${c.t("admin.content")}</label>
                            <div class="md-editor"
                                 data-md
                                 data-preview-url="/admin/markdown/preview"
                                    <#if _csrf??>
                                        data-csrf-name="${_csrf.parameterName}"
                                        data-csrf-token="${_csrf.token}"
                                    </#if>
                                 data-empty-text="${c.t("admin.fmt.previewEmpty")}"
                                 data-error-text="${c.t("admin.fmt.previewError")}">
                                <div class="md-toolbar" role="toolbar" aria-label="${c.t("admin.content")}">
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
                                <textarea class="form-control" id="content" name="content" rows="10">${itemForm.content!''}</textarea>
                                <div class="md-preview d-none content" aria-live="polite"></div>
                            </div>
                            <div class="form-text">${c.t("admin.itemForm.contentHint")}</div>
                        </div>

                        <div class="col-12" data-hint-for="MATERIAL_PDF">
                            <div class="be-alert be-alert--info mb-0">
                                <i class="bi bi-file-earmark-pdf"></i>
                                <span>${c.t("admin.upload.pdfOnlyMaterial")}</span>
                            </div>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label" for="attachmentUrl">${c.t("admin.pdf")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("itemForm.attachmentUrl")> is-invalid</#if>"
                                   id="attachmentUrl"
                                   name="attachmentUrl"
                                   maxlength="255"
                                   value="${itemForm.attachmentUrl!''}"
                                   placeholder="test.pdf">
                            <@fieldErrors "itemForm.attachmentUrl"/>
                            <div class="char-count" data-count-for="attachmentUrl"></div>
                            <div class="form-text">${c.t("admin.itemForm.pdfHint")}</div>
                        </div>

                        <div class="col-md-6">
                            <label class="form-label" for="pdfFile">${c.t("admin.pdf")} (upload)</label>
                            <input class="form-control"
                                   type="file"
                                   id="pdfFile"
                                   name="pdfFile"
                                   accept="application/pdf,.pdf">
                            <div class="form-text">${c.t("admin.upload.keepExisting")}</div>
                        </div>
                    </div>
                </section>

                <!-- Конструктор вопросов диагностики -->
                <section class="form-section diag-builder"
                         data-hint-for="DIAGNOSTIC"
                         hidden
                         data-diag-builder
                         data-question-label="${c.t("admin.diagnostic.questionNumber", "{0}")}"
                         data-question-max="${c.t("admin.diagnostic.questionMax", "{0}")}">
                    <div>
                        <h2 class="form-section__title"><i class="bi bi-clipboard2-pulse text-primary me-1"></i> ${c.t("admin.diagnostic.title")}</h2>
                        <p class="form-section__sub mb-0">${c.t("admin.itemForm.diagnosticHint")}</p>
                    </div>

                    <div class="diag-summary">
                        <div class="diag-summary__numbers">
                            <span>${c.t("admin.diagnostic.countLabel")} <b data-diag-count>0</b></span>
                            <span>${c.t("admin.diagnostic.maxLabel")} <b data-diag-max>0</b></span>
                        </div>
                        <div class="diag-summary__levels">
                            <span class="tag tag--success">${c.t("admin.diagnostic.level.LOW")}: <span data-diag-low>—</span></span>
                            <span class="tag tag--warning">${c.t("admin.diagnostic.level.MODERATE")}: <span data-diag-moderate>—</span></span>
                            <span class="tag tag--danger">${c.t("admin.diagnostic.level.HIGH")}: <span data-diag-high>—</span></span>
                        </div>
                        <p class="form-text mb-0">${c.t("admin.diagnostic.scoringHint")}</p>
                    </div>

                    <p class="form-text mb-0" data-diag-empty>${c.t("admin.diagnostic.empty")}</p>
                    <ol class="diag-questions" data-diag-questions>
                        <#list itemForm.diagnosticQuestions as question>
                            <#if question??>
                                <@diagQuestion qi=question?index?c text=question.text!"" options=question.options/>
                            </#if>
                        </#list>
                    </ol>

                    <div>
                        <button type="button" class="btn btn-primary" data-diag-add-question>
                            ${c.t("admin.diagnostic.addQuestion")}
                        </button>
                    </div>

                    <template data-diag-question-template><@diagQuestion qi="__q__"/></template>
                    <template data-diag-option-template><@diagOption qi="__q__" oi="__o__"/></template>
                </section>

                <!-- Настройки нейроритуала -->
                <section class="form-section" data-hint-for="NEURO_RITUAL" hidden>
                    <h2 class="form-section__title"><i class="bi bi-clock-history text-primary me-1"></i> ${c.t("admin.itemForm.ritualSection")}</h2>
                    <p class="form-section__sub">${c.t("admin.itemForm.ritualHint")}</p>

                    <div class="row g-3">
                        <div class="col-md-8">
                            <label class="form-label" for="ritualTitle">${c.t("admin.itemForm.ritualTitle")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("itemForm.ritualTitle")> is-invalid</#if>"
                                   id="ritualTitle"
                                   name="ritualTitle"
                                   maxlength="255"
                                   value="${itemForm.ritualTitle!''}"
                                   placeholder="${c.t("admin.itemForm.ritualTitlePlaceholder")}">
                            <@fieldErrors "itemForm.ritualTitle"/>
                            <div class="char-count" data-count-for="ritualTitle"></div>
                        </div>

                        <div class="col-md-4">
                            <#assign freqVal = itemForm.ritualFrequencyPerWeek!7>
                            <label class="form-label" for="ritualFrequencyPerWeek">
                                ${c.t("admin.itemForm.ritualFrequency")}: <b id="freqOut">${freqVal?c}</b>
                            </label>
                            <input type="range"
                                   class="form-range mt-2"
                                   min="1"
                                   max="7"
                                   id="ritualFrequencyPerWeek"
                                   name="ritualFrequencyPerWeek"
                                   value="${freqVal?c}">
                            <@fieldErrors "itemForm.ritualFrequencyPerWeek"/>
                            <div class="form-text">${c.t("admin.itemForm.ritualFrequencyHint")}</div>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="ritualInstructions">${c.t("admin.itemForm.ritualInstructions")}</label>
                            <textarea class="form-control<#if isFieldInvalid("itemForm.ritualInstructions")> is-invalid</#if>"
                                      id="ritualInstructions"
                                      name="ritualInstructions"
                                      rows="4"
                                      placeholder="${c.t("admin.itemForm.ritualInstructionsPlaceholder")}">${itemForm.ritualInstructions!''}</textarea>
                            <@fieldErrors "itemForm.ritualInstructions"/>
                        </div>
                    </div>
                </section>
            </div>

            <div class="col-xxl-4">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.itemForm.settingsSection")}</h2>

                    <div class="form-check form-switch mt-2">
                        <input type="hidden" name="_isMandatory" value="on">
                        <input class="form-check-input"
                               type="checkbox"
                               role="switch"
                               id="isMandatory"
                               name="isMandatory"
                               value="true"
                               <#if itemForm.isMandatory!false>checked</#if>>
                        <label class="form-check-label fw-bold" for="isMandatory">${c.t("admin.items.col.mandatory")}</label>
                    </div>
                    <div class="form-text mb-3">${c.t("admin.itemForm.mandatoryHint")}</div>

                    <div class="form-check form-switch">
                        <input type="hidden" name="_isActive" value="on">
                        <input class="form-check-input"
                               type="checkbox"
                               role="switch"
                               id="isActive"
                               name="isActive"
                               value="true"
                               <#if itemForm.isActive!false>checked</#if>>
                        <label class="form-check-label fw-bold" for="isActive">${c.t("admin.enabled")}</label>
                    </div>
                    <div class="form-text">${c.t("admin.itemForm.activeHint")}</div>

                    <#if !isNew && item.itemType == "CONTROL">
                        <a href="/admin/items/${item.id?c}/questions" class="btn btn-sm btn-outline-primary mt-3">
                            <i class="bi bi-patch-question me-1"></i> ${c.t("admin.quiz.button")}
                        </a>
                    </#if>
                </section>
            </div>
        </div>

        <div class="save-bar">
            <span class="save-bar__note" data-dirty-note data-dirty-text="${c.t("admin.saveBar.dirty")}">
                <i class="bi bi-check2-circle"></i> ${c.t("admin.saveBar.clean")}
            </span>
            <a href="/admin/modules/${module.id?c}/items" class="btn btn-outline-primary">${c.t("admin.cancel")}</a>
            <button type="submit" class="btn btn-primary">
                <i class="bi bi-check-lg me-1"></i> <#if isNew>${c.t("admin.itemForm.add")}<#else>${c.t("admin.save")}</#if>
            </button>
        </div>
    </form>

</@a.admin>