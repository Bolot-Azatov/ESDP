<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=i.t(isAdmin?then("curator.students.titleAll", "curator.students.titleMine"))>
    <link rel="stylesheet" href="/css/curator-students.css">

    <section class="section">
        <div class="wrap">
            <span class="eyebrow">${i.t("curator.eyebrow")}</span>
            <h1 class="h2">${i.t(isAdmin?then("curator.students.titleAll", "curator.students.titleMine"))}</h1>

            <#if students?has_content>
                <div class="card students-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>${i.t("curator.students.student")}</th>
                            <th>${i.t("curator.students.course")}</th>
                            <th>${i.t("curator.students.progress")}</th>
                            <th>${i.t("curator.students.lastItem")}</th>
                            <th>${i.t("curator.students.accessEnd")}</th>
                            <th>${i.t("curator.students.status")}</th>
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
                                <td>${s.lastItemTitle!i.t("curator.students.notStarted")}</td>
                                <td>${f.date(s.accessEndDate)}</td>
                                <td>
                                    ${i.t("curator.access.status." + s.status)}
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <@pg.pager page=page url="/curator/students" extra=""/>
            <#else>
                <div class="card">${i.t("curator.students.empty")}</div>
            </#if>
        </div>
    </section>
</@l.main>