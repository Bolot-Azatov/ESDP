<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin-form.ftlh" as af>

<@l.main title="Элементы модуля">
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
                    <h1 class="h2">Элементы модуля</h1>
                    <p class="muted">
                        Модуль ${module.orderIndex?c}. ${module.title}
                        <#if !module.isActive>· модуль выключен</#if>
                    </p>
                </div>
                <a href="/admin/modules/${module.id?c}/items/new" class="btn btn--primary sm">+ Новый элемент</a>
            </div>

            <#if itemMessage??>
                <div class="alert alert--success adm-alert">${itemMessage}</div>
            </#if>

            <#if items?has_content>
                <div class="card adm-table-wrap">
                    <table class="adm-table">
                        <thead>
                        <tr>
                            <th>№</th>
                            <th>Тип</th>
                            <th>Название</th>
                            <th>Обязательный</th>
                            <th>Видео</th>
                            <th>Перевод</th>
                            <th>Статус</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list items as item>
                            <tr <#if !item.isActive>class="adm-row--off"</#if>>
                                <td class="adm-num">${item.orderIndex?c}</td>
                                <td>${f.ruLabel(item.itemType)}</td>
                                <td class="adm-title">${item.title}</td>
                                <td><#if item.isMandatory>Да<#else>Нет</#if></td>
                                <td><#if item.videoUrl?has_content>Есть<#else>—</#if></td>
                                <td>
                                    <@af.translationLinks statuses=translationStatuses[item.id?c] baseUrl="/admin/items/${item.id?c}/translations/"/>
                                </td>
                                <td>
                                    <#if item.isActive>
                                        <span class="adm-badge adm-badge--on">Включён</span>
                                    <#else>
                                        <span class="adm-badge adm-badge--off">Выключен</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="adm-actions">
                                        <a href="/admin/items/${item.id?c}/edit" class="btn btn-secondary adm-btn">Редактировать</a>
                                        <form method="post" action="/admin/items/${item.id?c}/toggle">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <button type="submit" class="btn adm-btn <#if item.isActive>btn-secondary</#if>">
                                                <#if item.isActive>Выключить<#else>Включить</#if>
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
                <div class="card adm-empty">В этом модуле пока нет учебных элементов.</div>
            </#if>
        </div>
    </section>
</@l.main>
