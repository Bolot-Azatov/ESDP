<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>

<@l.main title=i.t("curator.card.title")>
    <link rel="stylesheet" href="/css/curator-students.css">
    <link rel="stylesheet" href="/css/diagnostic.css">

    <section class="section">
        <div class="wrap">
            <a href="/curator/students" class="admin-btn">${i.t("curator.card.back")}</a>

            <div class="card student-card__head">
                <span class="eyebrow">${i.t("curator.card.title")}</span>
                <h1 class="h2">${card.studentName}</h1>
                <p class="students-email">
                    ${card.studentEmail} · <#if card.studentPhone?has_content>${card.studentPhone}<#else>${i.t("curator.card.noPhone")}</#if>
                </p>

                <p><strong>${i.t("curator.card.course")}</strong> ${card.courseTitle}</p>

                <div class="big-bar" role="progressbar" aria-valuenow="${card.percent?c}" aria-valuemin="0" aria-valuemax="100">
                    <div class="big-bar__fill" style="width: ${card.percent?c}%"></div>
                </div>
                <p class="students-percent">${i.t("curator.card.progress", card.percent)}</p>

                <p class="students-email">
                    ${i.t("curator.card.accessEnd", f.date(card.accessEndDate))} ·
                    ${i.t("curator.access.status." + card.status)}
                </p>
            </div>

            <h2 class="student-card__title">${i.t("curator.card.program")}</h2>
            <#list card.modules as m>
                <div class="card student-card__module">
                    <h3>${i.t("curator.card.module", m.number, m.module.title)}</h3>
                    <#if m.items?has_content>
                        <ul class="student-card__items">
                            <#list m.items as item>
                                <#if card.completedItemIds?seq_contains(item.id)>
                                    <li class="student-card__item student-card__item--done">✓ ${item.title}</li>
                                <#else>
                                    <li class="student-card__item">○ ${item.title}<#if !(item.isMandatory!true)> ${i.t("curator.card.optional")}</#if></li>
                                </#if>
                            </#list>
                        </ul>
                    <#else>
                        <p class="students-email">${i.t("curator.card.emptyModule")}</p>
                    </#if>
                </div>
            </#list>

            <h2 class="student-card__title">${i.t("curator.card.practices")}</h2>
            <#if card.submissions?has_content>
                <div class="card students-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>${i.t("curator.card.task")}</th>
                            <th>${i.t("curator.card.date")}</th>
                            <th>${i.t("curator.card.status")}</th>
                            <th>${i.t("curator.card.action")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list card.submissions as s>
                            <tr>
                                <td>${s.itemTitle}</td>
                                <td>${f.dateTime(s.createdAt)}</td>
                                <td>
                                    ${i.t("curator.review.status." + s.status)}
                                </td>
                                <td><a href="/curator/submissions/${s.id?c}" class="admin-btn">${i.t("curator.card.open")}</a></td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card">${i.t("curator.card.noPractices")}</div>
            </#if>

            <#include "_diagnostics.ftlh">
        </div>
    </section>
</@l.main>