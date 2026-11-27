<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@cur.curator title=i.t(isAdmin?then("curator.students.titleAll", "curator.students.titleMine")) active="students">

    <#if students?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table be-table--stack be-table--stack-xl be-table--stack-xxl">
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
                        <td data-label="${i.t("curator.students.student")}">
                            <div class="student-cell">
                                <span class="avatar avatar--sm">${cur.initials(s.studentName)}</span>
                                <div class="min-w-0"><a href="/curator/students/${s.enrollmentId?c}">${s.studentName}</a><small>${s.studentEmail}</small></div>
                            </div>
                        </td>
                        <td data-label="${i.t("curator.students.course")}">${s.courseTitle}</td>
                        <td data-label="${i.t("curator.students.progress")}">
                            <div class="progress-cell" role="progressbar" aria-valuenow="${s.percent?c}" aria-valuemin="0" aria-valuemax="100">
                                <div class="be-progress be-progress--sm"><span class="be-progress__fill" data-progress="${s.percent?c}" style="width:0"></span></div>
                                <b>${s.percent?c}%</b>
                            </div>
                        </td>
                        <#if s.lastItemTitle?has_content>
                            <td data-label="${i.t("curator.students.lastItem")}">${s.lastItemTitle}</td>
                        <#else>
                            <td data-label="${i.t("curator.students.lastItem")}" class="text-secondary">${i.t("curator.students.notStarted")}</td>
                        </#if>
                        <td data-label="${i.t("curator.students.accessEnd")}" class="text-nowrap"><#if s.accessEndDate??>${f.date(s.accessEndDate)}<#else>—</#if></td>
                        <td data-label="${i.t("curator.students.status")}"><@cur.accessTag s.status/></td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <@pg.bePager page=page url="/curator/students"/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-people"></i></div>
            <#if isAdmin>
                <h3 class="h4">${i.t("curator.students.emptyAll")}</h3>
            <#else>
                <h3 class="h4">${i.t("curator.students.empty")}</h3>
                <p>${i.t("curator.students.emptyHint")}</p>
            </#if>
        </div>
    </#if>

</@cur.curator>
