<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/admin-form.ftlh" as af>

<#assign module = item.module>
<#assign course = module.course>
<#assign crumbs = [
    {"label": c.t("admin.menu.courses"), "url": "/admin/courses"},
    {"label": course.title, "url": "/admin/courses/" + course.id?c + "/modules"},
    {"label": module.title, "url": "/admin/modules/" + module.id?c + "/items"},
    {"label": item.title, "url": ""}
]>

<@a.admin title=c.t("admin.quiz.title")
active="courses"
subtitle=c.t("admin.quiz.hint", questions?size?c)
crumbs=crumbs
topActionUrl="#addQuestion"
topActionLabel=c.t("admin.quiz.new")
topActionIcon="bi-plus-lg"
hasConfirmModal=true>

    <#if quizMessage??>
        <div class="be-alert be-alert--success mb-3" role="status">
            <i class="bi bi-check-circle" aria-hidden="true"></i>
            <span>${quizMessage}</span>
        </div>
    </#if>

    <#if questions?has_content>
        <ol class="list-unstyled d-grid gap-3 mb-4">
            <#list questions as question>
                <li class="form-section">
                    <div class="d-flex flex-column flex-md-row justify-content-between align-items-start gap-3 mb-3">
                        <div class="d-flex align-items-start gap-2 min-w-0">
                            <span class="num-pill flex-shrink-0">${(question?index + 1)?c}</span>
                            <p class="fw-bold text-break mb-0" style="white-space:pre-line">${question.text}</p>
                        </div>
                        <form id="delete-question-${question.id?c}" method="post"
                              action="/admin/questions/${question.id?c}/delete" class="flex-shrink-0">
                            <#if _csrf??>
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            </#if>
                            <button type="button" class="btn btn-sm btn-outline-danger"
                                    data-bs-toggle="modal" data-bs-target="#confirmModal"
                                    data-confirm-form="delete-question-${question.id?c}"
                                    data-confirm-text="${c.t("admin.confirm.title")}: ${c.t("admin.quiz.delete")}?"
                                    data-confirm-ok="${c.t("admin.quiz.delete")}">
                                <i class="bi bi-trash me-1" aria-hidden="true"></i>${c.t("admin.quiz.delete")}
                            </button>
                        </form>
                    </div>
                    <ul class="list-unstyled d-grid gap-2 mb-0">
                        <#list question.options as option>
                            <li class="d-flex flex-wrap align-items-center gap-2 text-break">
                                <#if option.isCorrect>
                                    <i class="bi bi-check-circle-fill text-success" aria-hidden="true"></i>
                                <#else>
                                    <i class="bi bi-circle text-secondary" aria-hidden="true"></i>
                                </#if>
                                <span class="min-w-0 text-break">${option.text}</span>
                                <#if option.isCorrect>
                                    <span class="tag tag--success">${c.t("admin.quiz.correct")}</span>
                                </#if>
                            </li>
                        </#list>
                    </ul>
                </li>
            </#list>
        </ol>
    <#else>
        <div class="be-empty mb-4">
            <div class="be-empty__icon"><i class="bi bi-patch-question"></i></div>
            <h2 class="h4">${c.t("admin.quiz.empty")}</h2>
        </div>
    </#if>

    <section class="form-section" id="addQuestion">
        <h2 class="form-section__title mb-3">${c.t("admin.quiz.new")}</h2>
        <form method="post" action="/admin/items/${item.id?c}/questions">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>

            <div class="mb-3">
                <label for="quizQuestionText" class="form-label fw-semibold">${c.t("admin.quiz.text")}</label>
                <textarea class="form-control" id="quizQuestionText" name="text"
                          rows="3" maxlength="2000" required>${questionForm.text!''}</textarea>
                <@af.errors "questionForm.text"/>
            </div>

            <fieldset class="mb-3">
                <legend class="form-label fw-semibold fs-6">${c.t("admin.quiz.options")}</legend>
                <p class="form-section__sub">${c.t("admin.quiz.optionsHint")}</p>
                <#list questionForm.options as option>
                    <div class="d-flex align-items-center gap-2 mb-2 min-w-0">
                        <input class="form-check-input flex-shrink-0 mt-0" type="radio"
                               name="correctIndex" id="correct-option-${option?index}"
                               value="${option?index}"
                               aria-label="${c.t("admin.quiz.correct")} ${(option?index + 1)?c}"
                               <#if (questionForm.correctIndex!-1) == option?index>checked</#if>>
                        <label for="correct-option-${option?index}" class="visually-hidden">
                            ${c.t("admin.quiz.correct")} ${(option?index + 1)?c}
                        </label>
                        <input class="form-control min-w-0" type="text"
                               name="options[${option?index}]" maxlength="500"
                               value="${option!''}"
                               placeholder="${c.t("admin.quiz.optionPlaceholder", (option?index + 1)?c)}"
                               aria-label="${c.t("admin.quiz.optionPlaceholder", (option?index + 1)?c)}">
                    </div>
                </#list>
                <@af.errors "questionForm.options"/>
                <@af.errors "questionForm.correctIndex"/>
            </fieldset>

            <div class="d-flex flex-wrap gap-2">
                <button type="submit" class="btn btn-primary">${c.t("admin.quiz.add")}</button>
                <a href="/admin/modules/${module.id?c}/items" class="btn btn-outline-primary">
                    ${c.t("admin.quiz.back")}
                </a>
            </div>
        </form>
    </section>
</@a.admin>
