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

<#macro diagOption qi oi text="" score="">
    <li class="diag-option" data-diag-option>
        <input class="input diag-option__text" type="text" maxlength="500" data-field="text"
               name="diagnosticQuestions[${qi}].options[${oi}].text" value="${text}"
               placeholder="${c.t("admin.diagnostic.optionText")}" aria-label="${c.t("admin.diagnostic.optionText")}">
        <input class="input diag-option__score" type="number" min="0" max="100" step="1" data-field="score"
               name="diagnosticQuestions[${qi}].options[${oi}].score" value="${score}"
               aria-label="${c.t("admin.diagnostic.optionScore")}">
        <span class="diag-option__unit">${c.t("admin.diagnostic.pointsUnit")}</span>
        <button type="button" class="diag-option__delete" data-diag-remove-option
                title="${c.t("admin.diagnostic.deleteOption")}" aria-label="${c.t("admin.diagnostic.deleteOption")}">×</button>
    </li>
</#macro>

<#macro diagQuestion qi text="" options=[]>
    <li class="diag-question" data-diag-question>
        <div class="diag-question__head">
            <span class="diag-question__number" data-diag-number></span>
            <span class="adm-badge adm-badge--on" data-diag-question-max></span>
            <button type="button" class="btn btn-secondary adm-btn" data-diag-remove-question>${c.t("admin.diagnostic.deleteQuestion")}</button>
        </div>
        <textarea class="input" rows="2" maxlength="2000" data-field="question"
                  name="diagnosticQuestions[${qi}].text"
                  placeholder="${c.t("admin.diagnostic.questionPlaceholder")}">${text}</textarea>
        <#if qi != "__q__"><@af.errors "itemForm.diagnosticQuestions[${qi}].text"/></#if>
        <ul class="diag-options" data-diag-options>
            <#list options as option>
                <#if option??>
                    <@diagOption qi=qi oi=option?index?c text=option.text!"" score=(option.score??)?then(option.score?c, "")/>
                </#if>
            </#list>
        </ul>
        <p class="diag-question__warning" data-diag-no-options hidden>${c.t("admin.diagnostic.noOptions")}</p>
        <#if qi != "__q__"><@af.errors "itemForm.diagnosticQuestions[${qi}].options"/></#if>
        <div>
            <button type="button" class="btn btn-secondary adm-btn" data-diag-add-option>${c.t("admin.diagnostic.addOption")}</button>
        </div>
    </li>
</#macro>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/format-toolbar.css">
    <link rel="stylesheet" href="/css/diagnostic-builder.css">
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

            <form enctype="multipart/form-data" method="post"
                  action="<#if isNew>/admin/modules/${module.id?c}/items<#else>/admin/items/${item.id?c}</#if>"
                  class="card">
                <@af.errors "itemForm"/>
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

                    <#if !isNew>
                        <label class="field adm-form__full">
                            ${c.t("admin.itemForm.module")}
                            <select class="input" name="moduleId">
                                <#list modules as m>
                                    <option value="${m.id?c}"
                                            <#if itemForm.moduleId?? && itemForm.moduleId == m.id>selected</#if>>
                                        ${m.orderIndex?c}. ${m.title}
                                    </option>
                                </#list>
                            </select>
                            <span class="adm-hint">${c.t("admin.itemForm.moduleHint")}</span>
                            <@af.errors "itemForm.moduleId"/>
                        </label>
                    </#if>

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

                    <label class="field adm-form__full" data-hide-for="DIAGNOSTIC">
                        ${c.t("admin.content")}
                        <textarea class="input" name="content" rows="10" data-format>${itemForm.content!''}</textarea>
                        <span class="adm-hint">${c.t("admin.itemForm.contentHint")}</span>
                    </label>

                    <div class="adm-form__full diag-builder" data-hint-for="DIAGNOSTIC" hidden data-diag-builder
                         data-question-label="${c.t("admin.diagnostic.questionNumber", "{0}")}"
                         data-question-max="${c.t("admin.diagnostic.questionMax", "{0}")}">
                        <h2 class="diag-builder__title">${c.t("admin.diagnostic.title")}</h2>
                        <p class="adm-hint">${c.t("admin.itemForm.diagnosticHint")}</p>

                        <div class="diag-summary">
                            <div class="diag-summary__numbers">
                                <span>${c.t("admin.diagnostic.countLabel")} <b data-diag-count>0</b></span>
                                <span>${c.t("admin.diagnostic.maxLabel")} <b data-diag-max>0</b></span>
                            </div>
                            <div class="diag-summary__levels">
                                <span class="diag-level diag-level--low">${c.t("admin.diagnostic.level.LOW")}: <span data-diag-low>—</span></span>
                                <span class="diag-level diag-level--moderate">${c.t("admin.diagnostic.level.MODERATE")}: <span data-diag-moderate>—</span></span>
                                <span class="diag-level diag-level--high">${c.t("admin.diagnostic.level.HIGH")}: <span data-diag-high>—</span></span>
                            </div>
                            <p class="adm-hint">${c.t("admin.diagnostic.scoringHint")}</p>
                        </div>

                        <p class="adm-hint" data-diag-empty>${c.t("admin.diagnostic.empty")}</p>
                        <ol class="diag-questions" data-diag-questions>
                            <#list itemForm.diagnosticQuestions as question>
                                <#if question??>
                                    <@diagQuestion qi=question?index?c text=question.text!"" options=question.options/>
                                </#if>
                            </#list>
                        </ol>

                        <div>
                            <button type="button" class="btn btn--primary" data-diag-add-question>${c.t("admin.diagnostic.addQuestion")}</button>
                        </div>

                        <template data-diag-question-template><@diagQuestion qi="__q__"/></template>
                        <template data-diag-option-template><@diagOption qi="__q__" oi="__o__"/></template>
                    </div>

                    <label class="field adm-form__full">
                        ${c.t("admin.pdf")}
                        <input class="input" type="text" name="attachmentUrl" maxlength="255"
                               value="${itemForm.attachmentUrl!''}" placeholder="test.pdf">
                        <span class="adm-hint">${c.t("admin.itemForm.pdfHint")}</span>
                        <@af.errors "itemForm.attachmentUrl"/>
                        <input class="input" type="file" name="pdfFile" accept="application/pdf,.pdf">
                        <span class="adm-hint">${c.t("admin.upload.keepExisting")}</span>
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

                    <div class="adm-form__full" data-hint-for="NEURO_RITUAL" hidden>
                        <h2 style="font-size: 18px; margin: 12px 0 6px;">${c.t("admin.itemForm.ritualSection")}</h2>
                        <p class="adm-hint" style="margin-bottom: 12px;">${c.t("admin.itemForm.ritualHint")}</p>

                        <div style="display: flex; flex-direction: column; gap: 14px;">
                            <label class="field">
                                ${c.t("admin.itemForm.ritualTitle")}
                                <input class="input" type="text" name="ritualTitle" maxlength="255"
                                       value="${itemForm.ritualTitle!''}"
                                       placeholder="${c.t("admin.itemForm.ritualTitlePlaceholder")}">
                                <@af.errors "itemForm.ritualTitle"/>
                            </label>

                            <label class="field">
                                ${c.t("admin.itemForm.ritualInstructions")}
                                <textarea class="input" name="ritualInstructions" rows="4"
                                          placeholder="${c.t("admin.itemForm.ritualInstructionsPlaceholder")}">${itemForm.ritualInstructions!''}</textarea>
                                <@af.errors "itemForm.ritualInstructions"/>
                            </label>

                            <label class="field" style="max-width: 220px;">
                                ${c.t("admin.itemForm.ritualFrequency")}
                                <input class="input" type="number" name="ritualFrequencyPerWeek" min="1" max="7"
                                       value="<#if itemForm.ritualFrequencyPerWeek??>${itemForm.ritualFrequencyPerWeek?c}<#else>7</#if>">
                                <span class="adm-hint">${c.t("admin.itemForm.ritualFrequencyHint")}</span>
                                <@af.errors "itemForm.ritualFrequencyPerWeek"/>
                            </label>
                        </div>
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
    <script src="/js/diagnostic-builder.js" defer></script>
</@l.main>
