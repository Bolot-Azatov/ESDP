<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>

<@a.admin title=c.t("admin.corporateReport.title")
pageTitle=company
subtitle=c.t("admin.corporateReport.subtitle")
active="corporateClients"
topActionUrl="/admin/corporate-clients/csv?company=" + company?url('UTF-8')
topActionLabel=c.t("admin.corporateReport.download")
topActionIcon="bi-download"
secondaryActionUrl="/admin/corporate-clients"
secondaryActionLabel=c.t("admin.corporateReport.back")
secondaryActionIcon="bi-arrow-left">

    <#if rows?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("admin.corporateReport.col.employee")}</th>
                    <th>${c.t("admin.corporateReport.col.course")}</th>
                    <th>${c.t("admin.corporateReport.col.progress")}</th>
                    <th>${c.t("admin.corporateReport.col.lastLesson")}</th>
                    <th>${c.t("admin.corporateReport.col.accessEnd")}</th>
                    <th>${c.t("admin.corporateReport.col.status")}</th>
                </tr>
                </thead>
                <tbody>
                <#list rows as row>
                    <tr>
                        <td data-label="${c.t("admin.corporateReport.col.employee")}">
                            <div class="corporate-report__person">
                                <b>${row.studentName}</b>
                                <small class="text-secondary">${row.email}</small>
                            </div>
                        </td>
                        <td data-label="${c.t("admin.corporateReport.col.course")}">${row.courseTitle}</td>
                        <td data-label="${c.t("admin.corporateReport.col.progress")}">
                            <div class="d-flex align-items-center gap-2">
                                <div class="be-progress flex-grow-1" style="min-width:100px">
                                    <span class="be-progress__fill" style="width:${row.percent?c}%"></span>
                                </div>
                                <span class="small text-nowrap">${row.percent?c}%</span>
                            </div>
                        </td>
                        <td data-label="${c.t("admin.corporateReport.col.lastLesson")}">
                            <#if row.lastLessonTitle??>${row.lastLessonTitle}<#else><span class="text-secondary">${c.t("admin.corporateReport.notStarted")}</span></#if>
                        </td>
                        <td data-label="${c.t("admin.corporateReport.col.accessEnd")}" class="text-nowrap">${f.date(row.accessEndDate)}</td>
                        <td data-label="${c.t("admin.corporateReport.col.status")}">
                            <#if row.status == "ACTIVE">
                                <span class="tag tag--success">${f.label(row.status)}</span>
                            <#elseif row.status == "BLOCKED">
                                <span class="tag tag--danger">${f.label(row.status)}</span>
                            <#else>
                                <span class="tag">${f.label(row.status)}</span>
                            </#if>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-people"></i></div>
            <h2 class="h4">${c.t("admin.corporateReport.empty")}</h2>
        </div>
    </#if>
</@a.admin>
