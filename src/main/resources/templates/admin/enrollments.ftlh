<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>

<@l.main title="Управление доступами">

    <section class="section">
        <div class="wrap">

            <div style="margin-bottom: 24px;">
                <span class="eyebrow">Администрирование</span>
                <h1 class="h2">Доступы к курсам</h1>
            </div>

            <form method="get"
                  action="/admin/enrollments"
                  class="card"
                  style="margin-bottom: 24px;">

                <label for="courseId">Фильтр по курсу</label>

                <select id="courseId"
                        name="courseId"
                        class="input">

                    <option value="">Все курсы</option>

                    <#list courses as course>
                        <option value="${course.id?c}"
                                <#if selectedCourseId?? && selectedCourseId == course.id>
                        selected
                                </#if>>
                            ${course.title}
                        </option>
                    </#list>

                </select>

                <button type="submit" class="btn btn--primary">
                    Показать
                </button>

                <a href="/admin/enrollments"
                   class="btn btn-secondary">
                    Сбросить
                </a>

            </form>

            <#if enrollments?has_content>

                <div class="card admin-table-wrap">

                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Ученик</th>
                            <th>Email</th>
                            <th>Курс</th>
                            <th>Источник</th>
                            <th>Начало</th>
                            <th>Окончание</th>
                            <th>Статус</th>
                            <th>Куратор</th>
                        </tr>
                        </thead>

                        <tbody>
                        <#list enrollments as e>
                            <tr>

                                <td>#${e.id}</td>

                                <td>${e.studentName}</td>

                                <td>${e.email}</td>

                                <td>${e.courseTitle}</td>

                                <td>
                                    <#if e.sourceType == "PURCHASE">
                                        Покупка
                                    <#elseif e.sourceType == "CORPORATE">
                                        Корпоративный
                                    <#elseif e.sourceType == "GIFT">
                                        Подарок
                                    <#elseif e.sourceType == "MANUAL">
                                        Вручную
                                    <#else>
                                        ${e.sourceType}
                                    </#if>
                                </td>

                                <td>
                                    ${f.dateTime(e.accessStartDate)}
                                </td>

                                <td>
                                    ${f.dateTime(e.accessEndDate)}
                                </td>

                                <td>
                                    <#if e.status == "ACTIVE">
                                        <span style="color: var(--moss); font-weight: 600;">
                                            Активен
                                        </span>
                                    <#elseif e.status == "BLOCKED">
                                        <span style="color: #C62828;">
                                            Заблокирован
                                        </span>
                                    <#elseif e.status == "EXPIRED">
                                        <span style="color: var(--color-muted);">
                                            Истёк
                                        </span>
                                    <#else>
                                        ${e.status}
                                    </#if>
                                </td>

                                <td>${e.curatorName}</td>

                            </tr>
                        </#list>
                        </tbody>
                    </table>

                </div>

            <#else>

                <div class="card" style="text-align: center;">
                    <p>Доступы к курсам не найдены</p>
                </div>

            </#if>

        </div>
    </section>

</@l.main>
