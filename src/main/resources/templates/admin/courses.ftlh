<#import "../layout.ftlh" as l>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title="Курсы">
    <link rel="stylesheet" href="/css/admin-courses.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">Администрирование</span>
                    <h1 class="h2">Курсы</h1>
                </div>
                <a href="/admin/courses/new" class="admin-btn">+ Новый курс</a>
            </div>

            <#if courseMessage??>
                <div class="alert alert--success">${courseMessage}</div>
            </#if>

            <#if courses?has_content>
                <div class="card courses-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>Порядок</th>
                            <th>Название</th>
                            <th>Цена</th>
                            <th>Срок доступа</th>
                            <th>Статус</th>
                            <th>Действия</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list courses as course>
                            <tr>
                                <td>${course.sortOrder}</td>
                                <td><strong>${course.title}</strong></td>
                                <td>${course.price} ${course.currency}</td>
                                <td>${course.accessDurationDays} дн.</td>
                                <td>
                                    <#if course.isPublished>
                                        <span class="courses-status courses-status--on">Опубликован</span>
                                    <#else>
                                        <span class="courses-status courses-status--off">Черновик</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="courses-actions">
                                        <a href="/admin/courses/${course.id?c}/edit" class="admin-btn">Редактировать</a>
                                        <a href="/admin/courses/${course.id?c}/modules" class="admin-btn">Модули</a>
                                        <#if course.isPublished>
                                            <a href="/courses/${course.id?c}" class="admin-btn" target="_blank">На сайте</a>
                                        </#if>
                                        <form method="post" action="/admin/courses/${course.id?c}/publish">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <#if course.isPublished>
                                                <button type="submit" class="admin-btn admin-btn--danger">Снять с публикации</button>
                                            <#else>
                                                <button type="submit" class="admin-btn">Опубликовать</button>
                                            </#if>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <@pg.pager page=page url="/admin/courses" extra=""/>
            <#else>
                <div class="card">Курсов пока нет. Нажмите «+ Новый курс», чтобы добавить первый.</div>
            </#if>
        </div>
    </section>
</@l.main>