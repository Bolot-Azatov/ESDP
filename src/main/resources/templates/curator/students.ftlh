<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title="Мои ученики">
    <link rel="stylesheet" href="/css/curator-students.css">

    <section class="section">
        <div class="wrap">
            <span class="eyebrow">Кабинет куратора</span>
            <h1 class="h2"><#if isAdmin>Все ученики<#else>Мои ученики</#if></h1>

            <#if students?has_content>
                <div class="card students-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>Ученик</th>
                            <th>Курс</th>
                            <th>Прогресс</th>
                            <th>Последний урок</th>
                            <th>Доступ до</th>
                            <th>Статус</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list students as s>
                            <tr>
                                <td>
                                    <a href="/curator/students/${s.enrollmentId?c}"><strong>${s.studentName}</strong></a>
                                    <div class="students-email">${s.studentEmail}</div>
                                </td>
                                <td>${s.courseTitle}</td>
                                <td class="students-progress">
                                    <div class="big-bar" role="progressbar" aria-valuenow="${s.percent?c}" aria-valuemin="0" aria-valuemax="100">
                                        <div class="big-bar__fill" style="width: ${s.percent?c}%"></div>
                                    </div>
                                    <span class="students-percent">${s.percent}%</span>
                                </td>
                                <td>${s.lastItemTitle!'ещё не начинал'}</td>
                                <td>${f.date(s.accessEndDate)}</td>
                                <td>
                                    <#if s.status == "ACTIVE">Активен
                                    <#elseif s.status == "EXPIRED">Истёк
                                    <#elseif s.status == "BLOCKED">Заблокирован
                                    <#else>${s.status}
                                    </#if>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <@pg.pager page=page url="/curator/students" extra=""/>
            <#else>
                <div class="card">Вам пока не назначили учеников</div>
            </#if>
        </div>
    </section>
</@l.main>