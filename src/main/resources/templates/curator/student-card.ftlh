<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>

<@l.main title="Карточка ученика">
    <link rel="stylesheet" href="/css/curator-students.css">

    <section class="section">
        <div class="wrap">
            <a href="/curator/students" class="admin-btn">← К списку учеников</a>

            <div class="card student-card__head">
                <span class="eyebrow">Карточка ученика</span>
                <h1 class="h2">${card.studentName}</h1>
                <p class="students-email">
                    ${card.studentEmail}<#if card.studentPhone?has_content> · ${card.studentPhone}</#if>
                </p>

                <p><strong>Курс:</strong> ${card.courseTitle}</p>

                <div class="big-bar" role="progressbar" aria-valuenow="${card.percent?c}" aria-valuemin="0" aria-valuemax="100">
                    <div class="big-bar__fill" style="width: ${card.percent?c}%"></div>
                </div>
                <p class="students-percent">${card.percent}% программы завершено</p>

                <p class="students-email">
                    Доступ до ${f.date(card.accessEndDate)} ·
                    <#if card.status == "ACTIVE">Активен
                    <#elseif card.status == "EXPIRED">Истёк
                    <#elseif card.status == "BLOCKED">Заблокирован
                    <#else>${card.status}
                    </#if>
                </p>
            </div>

            <h2 class="student-card__title">Программа курса</h2>
            <#list card.modules as m>
                <div class="card student-card__module">
                    <h3>Модуль ${m.number}. ${m.module.title}</h3>
                    <#if m.items?has_content>
                        <ul class="student-card__items">
                            <#list m.items as item>
                                <#if card.completedItemIds?seq_contains(item.id)>
                                    <li class="student-card__item student-card__item--done">✓ ${item.title}</li>
                                <#else>
                                    <li class="student-card__item">○ ${item.title}<#if !(item.isMandatory!true)> (необязательный)</#if></li>
                                </#if>
                            </#list>
                        </ul>
                    <#else>
                        <p class="students-email">В модуле пока нет уроков</p>
                    </#if>
                </div>
            </#list>

            <h2 class="student-card__title">Ответы на практики</h2>
            <#if card.submissions?has_content>
                <div class="card students-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>Задание</th>
                            <th>Дата</th>
                            <th>Статус</th>
                            <th></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list card.submissions as s>
                            <tr>
                                <td>${s.itemTitle}</td>
                                <td>${f.dateTime(s.createdAt)}</td>
                                <td>
                                    <#if s.status == "SUBMITTED">На проверке
                                    <#elseif s.status == "REVISION_NEEDED">На доработку
                                    <#elseif s.status == "APPROVED">Принято
                                    <#else>${s.status}
                                    </#if>
                                </td>
                                <td><a href="/curator/submissions/${s.id?c}" class="admin-btn">Открыть</a></td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card">Ученик ещё не отправлял ответов на практики</div>
            </#if>
        </div>
    </section>
</@l.main>