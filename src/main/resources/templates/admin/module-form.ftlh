<#import "../layout.ftlh" as l>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title="Редактирование модуля">
    <link rel="stylesheet" href="/css/admin-structure.css">
    <section class="section">
        <div class="wrap">
            <#assign course = module.course>
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">Курсы</a> /
                <a href="/admin/courses/${course.id?c}/modules">${course.title}</a> /
                ${module.title}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2">Редактирование модуля</h1>
                </div>
            </div>

            <form method="post" action="/admin/modules/${module.id?c}" class="card">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <div class="adm-form__grid">
                    <label class="field">
                        Название
                        <input class="input" type="text" name="title" maxlength="255" value="${moduleForm.title!''}">
                        <@af.errors "moduleForm.title"/>
                    </label>

                    <label class="field">
                        Порядковый номер
                        <input class="input" type="number" name="orderIndex" min="1"
                               value="<#if moduleForm.orderIndex??>${moduleForm.orderIndex?c}</#if>">
                        <span class="adm-hint">Модули на сайте идут по этому номеру.</span>
                        <@af.errors "moduleForm.orderIndex"/>
                    </label>

                    <label class="field adm-form__full">
                        Цель модуля
                        <textarea class="input" name="goal" rows="4">${moduleForm.goal!''}</textarea>
                        <span class="adm-hint">Показывается в программе курса под названием модуля.</span>
                    </label>
                </div>

                <div class="adm-form__actions">
                    <button type="submit" class="btn btn--primary">Сохранить</button>
                    <a href="/admin/courses/${course.id?c}/modules" class="btn btn-secondary">Отмена</a>
                </div>
            </form>
        </div>
    </section>
</@l.main>
