<#import "../layout.ftlh" as l>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title="Модули курса">
    <link rel="stylesheet" href="/css/admin-structure.css">
    <section class="section">
        <div class="wrap">
            <nav class="crumbs adm-crumbs">
                <a href="/admin/courses">Курсы</a> / ${course.title}
            </nav>

            <div class="adm-head">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2">Модули курса</h1>
                    <p class="muted">${course.title}</p>
                    <div class="adm-course-langs">
                        <span class="adm-sub">Перевод курса:</span>
                        <@af.translationLinks statuses=courseTranslationStatuses baseUrl="/admin/courses/${course.id?c}/translations/"/>
                    </div>
                </div>
                <#if course.isPublished>
                    <a href="/courses/${course.id?c}" class="btn btn-secondary sm" target="_blank">Курс на сайте</a>
                </#if>
            </div>

            <#if moduleMessage??>
                <div class="alert alert--success adm-alert">${moduleMessage}</div>
            </#if>

            <#if modules?has_content>
                <div class="card adm-table-wrap">
                    <table class="adm-table">
                        <thead>
                        <tr>
                            <th>№</th>
                            <th>Модуль</th>
                            <th>Элементов</th>
                            <th>Перевод</th>
                            <th>Статус</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list modules as module>
                            <tr <#if !module.isActive>class="adm-row--off"</#if>>
                                <td class="adm-num">${module.orderIndex?c}</td>
                                <td>
                                    <div class="adm-title">${module.title}</div>
                                    <#if module.goal?has_content>
                                        <div class="adm-sub">${module.goal?truncate(160)}</div>
                                    </#if>
                                </td>
                                <td>${module.items?size}</td>
                                <td>
                                    <@af.translationLinks statuses=translationStatuses[module.id?c] baseUrl="/admin/modules/${module.id?c}/translations/"/>
                                </td>
                                <td>
                                    <#if module.isActive>
                                        <span class="adm-badge adm-badge--on">Включён</span>
                                    <#else>
                                        <span class="adm-badge adm-badge--off">Выключен</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="adm-actions">
                                        <a href="/admin/modules/${module.id?c}/edit" class="btn btn-secondary adm-btn">Редактировать</a>
                                        <a href="/admin/modules/${module.id?c}/items" class="btn btn-secondary adm-btn">Элементы</a>
                                        <form method="post" action="/admin/modules/${module.id?c}/toggle">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <button type="submit" class="btn adm-btn <#if module.isActive>btn-secondary</#if>">
                                                <#if module.isActive>Выключить<#else>Включить</#if>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card adm-empty">В этом курсе пока нет модулей. Добавьте первый ниже.</div>
            </#if>

            <form method="post" action="/admin/courses/${course.id?c}/modules" class="card adm-form">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <h2>Добавить модуль</h2>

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
                        <@af.errors "moduleForm.orderIndex"/>
                    </label>

                    <label class="field adm-form__full">
                        Цель модуля
                        <textarea class="input" name="goal" rows="3">${moduleForm.goal!''}</textarea>
                        <span class="adm-hint">Показывается в программе курса под названием модуля.</span>
                    </label>
                </div>

                <button type="submit" class="btn btn--primary">Добавить модуль</button>
            </form>
        </div>
    </section>
</@l.main>
