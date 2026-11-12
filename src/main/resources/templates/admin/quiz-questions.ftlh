<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title=c.t("admin.quiz.title")>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/admin-quiz.css">
    <section class="section">
        <div class="wrap">
            <#assign module = item.module>
            <#assign course = module.course>
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">${c.t("admin.menu.courses")}</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                <a href="/admin/modules/${module.id?c}/items">${module.title}</a> /
                ${item.title}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.quiz.title")}</h1>
                    <p class="muted">${c.t("admin.quiz.hint", questions?size?c)}</p>
                </div>
            </div>

            <#if quizMessage??>
                <div class="alert alert--success adm-alert">${quizMessage}</div>
            </#if>

            <#if questions?has_content>
                <ol class="quiz-admin">
                    <#list questions as question>
                        <li class="card quiz-admin__item">
                            <div class="quiz-admin__head">
                                <p class="quiz-admin__text">${question.text}</p>
                                <form method="post" action="/admin/questions/${question.id?c}/delete">
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="btn btn-secondary adm-btn">${c.t("admin.quiz.delete")}</button>
                                </form>
                            </div>
                            <ul class="quiz-admin__options">
                                <#list question.options as option>
                                    <li class="<#if option.isCorrect>is-correct</#if>">
                                        ${option.text}
                                        <#if option.isCorrect><span class="adm-badge adm-badge--on">${c.t("admin.quiz.correct")}</span></#if>
                                    </li>
                                </#list>
                            </ul>
                        </li>
                    </#list>
                </ol>
            <#else>
                <div class="card adm-empty">${c.t("admin.quiz.empty")}</div>
            </#if>

            <form method="post" action="/admin/items/${item.id?c}/questions" class="card adm-form quiz-admin__form">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <h2 class="quiz-admin__title">${c.t("admin.quiz.new")}</h2>

                <label class="field">
                    ${c.t("admin.quiz.text")}
                    <textarea class="input" name="text" rows="3">${questionForm.text!''}</textarea>
                    <@af.errors "questionForm.text"/>
                </label>

                <div class="field">
                    ${c.t("admin.quiz.options")}
                    <span class="adm-hint">${c.t("admin.quiz.optionsHint")}</span>
                    <#list questionForm.options as option>
                        <div class="quiz-admin__option">
                            <input type="radio" name="correctIndex" value="${option?index}"
                                   aria-label="${c.t("admin.quiz.correct")}"
                                   <#if (questionForm.correctIndex!-1) == option?index>checked</#if>>
                            <input class="input" type="text" name="options[${option?index}]" maxlength="500"
                                   value="${option!''}" placeholder="${c.t("admin.quiz.optionPlaceholder", (option?index + 1)?c)}">
                        </div>
                    </#list>
                    <@af.errors "questionForm.options"/>
                    <@af.errors "questionForm.correctIndex"/>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary">${c.t("admin.quiz.add")}</button>
                    <a href="/admin/modules/${module.id?c}/items" class="btn btn-secondary">${c.t("admin.quiz.back")}</a>
                </div>
            </form>
        </div>
    </section>
</@l.main>
