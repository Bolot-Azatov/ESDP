<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<#-- Параметры фильтра для ссылок: курс сохраняется при клике по карточкам, оба фильтра — при перелистывании -->
<#assign courseParam = (selectedCourseId??)?then("courseId=" + selectedCourseId + "&", "")>
<#assign statusParam = selectedStatus?has_content?then("status=" + selectedStatus + "&", "")>

<@c.cabinet title=c.t("cabinet.menu.practices") active="practices">

    <div class="pr-stats">
        <a href="/cabinet/practices?${courseParam}" class="pr-stat<#if !selectedStatus?has_content> is-active</#if>">
            <span class="pr-stat__number">${stats.totalCount}</span>
            <span class="pr-stat__label">${c.t("cabinet.practices.stats.total")}</span>
        </a>
        <a href="/cabinet/practices?${courseParam}status=SUBMITTED" class="pr-stat<#if selectedStatus == "SUBMITTED"> is-active</#if>">
            <span class="pr-stat__number">${stats.submittedCount}</span>
            <span class="pr-stat__label">${c.t("lesson.practice.status.SUBMITTED")}</span>
        </a>
        <a href="/cabinet/practices?${courseParam}status=REVISION_NEEDED" class="pr-stat<#if selectedStatus == "REVISION_NEEDED"> is-active</#if>">
            <span class="pr-stat__number">${stats.revisionNeededCount}</span>
            <span class="pr-stat__label">${c.t("lesson.practice.status.REVISION_NEEDED")}</span>
        </a>
        <a href="/cabinet/practices?${courseParam}status=APPROVED" class="pr-stat<#if selectedStatus == "APPROVED"> is-active</#if>">
            <span class="pr-stat__number">${stats.approvedCount}</span>
            <span class="pr-stat__label">${c.t("lesson.practice.status.APPROVED")}</span>
        </a>
    </div>

    <form method="get" action="/cabinet/practices" class="pr-filter">
        <label>
            ${c.t("cabinet.practices.course")}
            <select name="courseId" class="input">
                <option value="">${c.t("cabinet.practices.allCourses")}</option>
                <#list courses as course>
                    <option value="${course.id}" <#if (selectedCourseId!0) == course.id>selected</#if>>${course.title}</option>
                </#list>
            </select>
        </label>
        <label>
            ${c.t("cabinet.practices.status")}
            <select name="status" class="input">
                <option value="">${c.t("cabinet.practices.allStatuses")}</option>
                <#list statuses as s>
                    <option value="${s.name()}" <#if selectedStatus == s.name()>selected</#if>>${c.t("lesson.practice.status." + s.name())}</option>
                </#list>
            </select>
        </label>
        <button type="submit" class="btn btn--primary">${c.t("cabinet.practices.show")}</button>
        <#if selectedStatus?has_content || selectedCourseId??>
            <a href="/cabinet/practices" class="btn btn-secondary">${c.t("cabinet.practices.reset")}</a>
        </#if>
    </form>

    <#if practices?has_content>
        <div class="card pr-table-wrap">
            <table class="pr-table">
                <thead>
                <tr>
                    <th>${c.t("cabinet.practices.lesson")}</th>
                    <th>${c.t("cabinet.practices.courseCol")}</th>
                    <th>${c.t("cabinet.practices.date")}</th>
                    <th>${c.t("cabinet.practices.status")}</th>
                    <th>${c.t("cabinet.practices.feedback")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list practices as p>
                    <tr class="pr-row" data-detail-url="/cabinet/practices/${p.submissionId}" title="${c.t("cabinet.practices.openHint")}">
                        <td>
                            <span class="pr-row__title">${p.itemTitle}</span>
                            <#if !p.feedbackViewed><span class="pr-new">${c.t("cabinet.practices.new")}</span></#if>
                        </td>
                        <td>${p.courseTitle}</td>
                        <td>${f.dateTime(p.submittedAt)}</td>
                        <td><span class="pr-status pr-status--${p.status?string?lower_case}">${c.t("lesson.practice.status." + p.status)}</span></td>
                        <td class="pr-preview">
                            <#if p.curatorFeedback?has_content>
                                <#if p.curatorFeedback?length gt 80>${p.curatorFeedback[0..79]}…<#else>${p.curatorFeedback}</#if>
                            <#else>—</#if>
                        </td>
                        <td><a href="/learn/${p.courseId}/lessons/${p.itemId}">${c.t("cabinet.practices.toLesson")}</a></td>
                    </tr>
                    <tr class="pr-detail" hidden>
                        <td colspan="6"></td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
        <@pg.pager page=page url="/cabinet/practices" extra=courseParam + statusParam/>
    <#else>
        <div class="card pr-empty">
            <p>${c.t("cabinet.practices.empty")}</p>
            <a href="/cabinet/courses" class="btn btn--primary">${c.t("cabinet.menu.courses")}</a>
        </div>
    </#if>

    <script src="/js/practices.js"></script>
</@c.cabinet>
