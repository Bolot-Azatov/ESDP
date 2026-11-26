<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@cur.curator title=i.t("curator.submissions.title") active="submissions">

    <#if reviewSuccess??>
        <div class="be-alert be-alert--success mb-3" role="status"><i class="bi bi-check-circle"></i><span>${i.t("curator.submissions.saved")}</span></div>
    </#if>

    <form class="panel mb-3" method="get" action="/curator/submissions">
        <div class="row g-2 align-items-end">
            <div class="col-md-6 col-xl-4">
                <label class="form-label" for="fStatus">${i.t("curator.submissions.filter")}</label>
                <select class="form-select" id="fStatus" name="status">
                    <#list statuses as s>
                        <option value="${s.name()}"<#if selectedStatus == s> selected</#if>>${i.t("curator.review.status." + s.name())}</option>
                    </#list>
                </select>
            </div>
            <div class="col-md-6 col-xl-4 d-flex gap-2">
                <button type="submit" class="btn btn-primary">${i.t("curator.submissions.show")}</button>
                <#if selectedStatus != "SUBMITTED">
                    <a href="/curator/submissions" class="btn btn-outline-primary">${i.t("curator.submissions.reset")}</a>
                </#if>
            </div>
        </div>
    </form>

    <#if submissions?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table be-table--stack be-table--stack-xl be-table--stack-xxl">
                <thead>
                <tr>
                    <th>${i.t("curator.submissions.date")}</th>
                    <th>${i.t("curator.submissions.student")}</th>
                    <th>${i.t("curator.submissions.courseModule")}</th>
                    <th>${i.t("curator.submissions.task")}</th>
                    <th>${i.t("curator.submissions.status")}</th>
                    <th><span class="visually-hidden">${i.t("curator.submissions.action")}</span></th>
                </tr>
                </thead>
                <tbody>
                <#list submissions as sub>
                    <tr>
                        <td data-label="${i.t("curator.submissions.date")}" class="text-nowrap text-secondary">${f.dateTime(sub.createdAt)}</td>
                        <td data-label="${i.t("curator.submissions.student")}">
                            <div class="student-cell">
                                <span class="avatar avatar--sm">${cur.initials(sub.studentName)}</span>
                                <div class="min-w-0"><b>${sub.studentName}</b><small>${sub.studentEmail}</small></div>
                            </div>
                        </td>
                        <td data-label="${i.t("curator.submissions.courseModule")}">
                            <div>${sub.courseTitle}</div>
                            <small class="text-secondary">${i.t("curator.submissions.module", sub.moduleNumber, sub.moduleTitle)}</small>
                        </td>
                        <td data-label="${i.t("curator.submissions.task")}" class="fw-bold">${sub.itemTitle}</td>
                        <td data-label="${i.t("curator.submissions.status")}"><@cur.reviewTag sub.status/></td>
                        <td data-label="" class="text-end">
                            <#if sub.status == "SUBMITTED">
                                <a href="/curator/submissions/${sub.id?c}" class="btn btn-sm btn-primary">${i.t("curator.submissions.check")}</a>
                            <#else>
                                <a href="/curator/submissions/${sub.id?c}" class="btn btn-sm btn-outline-primary">${i.t("curator.card.open")}</a>
                            </#if>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <@pg.bePager page=page url="/curator/submissions" extra="status=" + selectedStatus.name() + "&"/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-clipboard-check"></i></div>
            <h3 class="h4">${i.t("curator.submissions.empty", i.t("curator.review.status." + selectedStatus.name()))}</h3>
        </div>
    </#if>

</@cur.curator>
