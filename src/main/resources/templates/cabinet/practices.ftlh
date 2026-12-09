<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<#assign courseParam = (selectedCourseId??)?then("courseId=" + selectedCourseId + "&", "")>
<#assign statusParam = selectedStatus?has_content?then("status=" + selectedStatus + "&", "")>
<#assign statusTag = {"SUBMITTED": "tag--blue", "REVISION_NEEDED": "tag--warning", "APPROVED": "tag--success"}>

<@c.cabinet title=c.t("cabinet.menu.practices") active="practices" redesign=true>

    <div class="row g-3 mb-4">
        <div class="col-6 col-lg-3">
            <a href="/cabinet/practices?${courseParam}" class="stat-filter<#if !selectedStatus?has_content> is-active</#if>">
                <b>${stats.totalCount}</b><span>${c.t("cabinet.practices.stats.total")}</span>
            </a>
        </div>
        <div class="col-6 col-lg-3">
            <a href="/cabinet/practices?${courseParam}status=SUBMITTED" class="stat-filter<#if selectedStatus == "SUBMITTED"> is-active</#if>">
                <b>${stats.submittedCount}</b><span>${c.t("lesson.practice.status.SUBMITTED")}</span>
            </a>
        </div>
        <div class="col-6 col-lg-3">
            <a href="/cabinet/practices?${courseParam}status=REVISION_NEEDED" class="stat-filter<#if selectedStatus == "REVISION_NEEDED"> is-active</#if>">
                <b>${stats.revisionNeededCount}</b><span>${c.t("lesson.practice.status.REVISION_NEEDED")}</span>
            </a>
        </div>
        <div class="col-6 col-lg-3">
            <a href="/cabinet/practices?${courseParam}status=APPROVED" class="stat-filter<#if selectedStatus == "APPROVED"> is-active</#if>">
                <b>${stats.approvedCount}</b><span>${c.t("lesson.practice.status.APPROVED")}</span>
            </a>
        </div>
    </div>

    <form method="get" action="/cabinet/practices" class="panel mb-3">
        <div class="row g-2 align-items-end">
            <div class="col-md-6 col-xl-5">
                <label class="form-label" for="fCourse">${c.t("cabinet.practices.course")}</label>
                <select class="form-select" id="fCourse" name="courseId">
                    <option value="">${c.t("cabinet.practices.allCourses")}</option>
                    <#list courses as course>
                        <option value="${course.id?c}" <#if (selectedCourseId!0) == course.id>selected</#if>>${course.title}</option>
                    </#list>
                </select>
            </div>
            <div class="col-md-6 col-xl-4">
                <label class="form-label" for="fStatus">${c.t("cabinet.practices.status")}</label>
                <select class="form-select" id="fStatus" name="status">
                    <option value="">${c.t("cabinet.practices.allStatuses")}</option>
                    <#list statuses as s>
                        <option value="${s.name()}" <#if selectedStatus == s.name()>selected</#if>>${c.t("lesson.practice.status." + s.name())}</option>
                    </#list>
                </select>
            </div>
            <div class="col-12 col-xl-3 d-flex gap-2">
                <button type="submit" class="btn btn-primary flex-grow-1">${c.t("cabinet.practices.show")}</button>
                <#if selectedStatus?has_content || selectedCourseId??>
                    <a href="/cabinet/practices" class="btn btn-outline-primary">${c.t("cabinet.practices.reset")}</a>
                </#if>
            </div>
        </div>
    </form>

    <#if practices?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("cabinet.practices.lesson")}</th>
                    <th class="d-none d-xxl-table-cell">${c.t("cabinet.practices.courseCol")}</th>
                    <th>${c.t("cabinet.practices.date")}</th>
                    <th>${c.t("cabinet.practices.status")}</th>
                    <th>${c.t("cabinet.practices.feedback")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list practices as p>
                    <tr class="pr-row" data-detail-url="/cabinet/practices/${p.submissionId}" title="${c.t("cabinet.practices.openHint")}">
                        <td data-label="${c.t("cabinet.practices.lesson")}" style="min-width: 10rem">
                            ${p.itemTitle}<#if !p.feedbackViewed><span class="pr-new">${c.t("cabinet.practices.new")}</span></#if>
                        </td>
                        <td data-label="${c.t("cabinet.practices.courseCol")}" class="text-secondary d-none d-xxl-table-cell">${p.courseTitle}</td>
                        <td data-label="${c.t("cabinet.practices.date")}" class="text-nowrap">${f.dateTime(p.submittedAt)}</td>
                        <td data-label="${c.t("cabinet.practices.status")}" class="text-nowrap">
                            <span class="tag ${statusTag[p.status?string]!""}">${c.t("lesson.practice.status." + p.status)}</span>
                        </td>
                        <td data-label="${c.t("cabinet.practices.feedback")}" class="text-secondary">
                            <#if p.curatorFeedback?has_content>
                                <#if p.curatorFeedback?length gt 80>${p.curatorFeedback[0..79]}…<#else>${p.curatorFeedback}</#if>
                            <#else>—</#if>
                        </td>
                        <td data-label="" class="text-nowrap text-end">
                            <a href="/learn/${p.courseId}/lessons/${p.itemId}" class="btn btn-sm btn-outline-primary">${c.t("cabinet.practices.toLesson")}</a>
                            <button type="button" class="pr-toggle ms-2"
                                    aria-label="${c.t("cabinet.practices.openHint")?html}"
                                    aria-expanded="false"
                                    aria-controls="practice-detail-${p.submissionId?c}">
                                <i class="bi bi-chevron-down" aria-hidden="true"></i>
                            </button>
                        </td>
                    </tr>
                    <tr class="pr-detail" id="practice-detail-${p.submissionId?c}" hidden>
                        <td colspan="6"></td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
        <@pg.bePager page=page url="/cabinet/practices" extra=courseParam + statusParam/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-clipboard-check"></i></div>
            <p>${c.t("cabinet.practices.empty")}</p>
            <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

    <script src="/js/practices.js"></script>
</@c.cabinet>
