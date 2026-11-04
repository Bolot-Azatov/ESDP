<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=i.t("curator.submissions.title")>
    <section class="section">
        <div class="wrap">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 12px;">
                <div>
                    <span class="eyebrow">${i.t("curator.eyebrow")}</span>
                    <h1 class="h2" style="margin-bottom: 0;">${i.t("curator.submissions.title")}</h1>
                </div>
                <a href="/curator" class="btn btn-secondary sm">${i.t("curator.submissions.back")}</a>
            </div>

            <#if reviewSuccess??>
                <div class="alert alert--success" style="margin-bottom: 20px;">
                    ${i.t("curator.submissions.saved")}
                </div>
            </#if>

            <form method="get" action="/curator/submissions" class="card" style="padding: 16px 20px; margin-bottom: 24px;">
                <div style="display: flex; flex-wrap: wrap; gap: 16px; align-items: flex-end;">
                    <div style="flex: 1 1 240px;">
                        <label for="status" style="font-size: 13px; margin-bottom: 4px;">${i.t("curator.submissions.filter")}</label>
                        <select id="status" name="status" class="input" style="margin: 0; min-height: 40px; padding: 6px 12px; background: var(--w);">
                            <#list statuses as s>
                                <option value="${s.name()}" <#if selectedStatus == s>selected</#if>>
                                    ${i.t("curator.review.status." + s.name())}
                                </option>
                            </#list>
                        </select>
                    </div>

                    <div style="display: flex; gap: 8px;">
                        <button type="submit" class="btn btn--primary" style="padding: 8px 18px; font-size: 14px;">${i.t("curator.submissions.show")}</button>
                        <#if selectedStatus != "SUBMITTED">
                            <a href="/curator/submissions" class="btn btn-secondary" style="padding: 8px 14px; font-size: 14px;">${i.t("curator.submissions.reset")}</a>
                        </#if>
                    </div>
                </div>
            </form>

            <#if submissions?has_content>
                <div class="card" style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;">
                        <thead>
                        <tr style="border-bottom: 2px solid var(--line);">
                            <th style="padding: 12px 10px;">${i.t("curator.submissions.date")}</th>
                            <th style="padding: 12px 10px;">${i.t("curator.submissions.student")}</th>
                            <th style="padding: 12px 10px;">${i.t("curator.submissions.courseModule")}</th>
                            <th style="padding: 12px 10px;">${i.t("curator.submissions.task")}</th>
                            <th style="padding: 12px 10px;">${i.t("curator.submissions.status")}</th>
                            <th style="padding: 12px 10px; text-align: right;">${i.t("curator.submissions.action")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list submissions as sub>
                            <tr style="border-bottom: 1px solid var(--line);">
                                <td style="padding: 14px 10px; color: var(--color-muted); white-space: nowrap;">
                                    ${f.dateTime(sub.createdAt)}
                                </td>
                                <td style="padding: 14px 10px;">
                                    <div style="font-weight: 600;">${sub.studentName}</div>
                                    <div style="color: var(--color-muted); font-size: 13px;">${sub.studentEmail}</div>
                                </td>
                                <td style="padding: 14px 10px;">
                                    <div>${sub.courseTitle}</div>
                                    <div style="color: var(--color-muted); font-size: 13px;">${i.t("curator.submissions.module", sub.moduleNumber, sub.moduleTitle)}</div>
                                </td>
                                <td style="padding: 14px 10px; font-weight: 600;">
                                    ${sub.itemTitle}
                                </td>
                                <td style="padding: 14px 10px;">
                                    <#if sub.status == "SUBMITTED">
                                        <span class="tag" style="background: var(--mint); color: var(--moss); font-size: 12px; font-weight: 600;">${i.t("curator.review.status.SUBMITTED")}</span>
                                    <#elseif sub.status == "REVISION_NEEDED">
                                        <span class="tag" style="background: #FCEBD0; color: #9A5B00; font-size: 12px; font-weight: 600;">${i.t("curator.review.status.REVISION_NEEDED")}</span>
                                    <#elseif sub.status == "APPROVED">
                                        <span class="tag" style="background: var(--moss); color: var(--w); font-size: 12px; font-weight: 600;">${i.t("curator.review.status.APPROVED")}</span>
                                    <#else>
                                        <span class="tag" style="background: var(--bg); font-size: 12px;">${i.t("curator.review.status." + sub.status)}</span>
                                    </#if>
                                </td>
                                <td style="padding: 14px 10px; text-align: right; white-space: nowrap;">
                                    <a href="/curator/submissions/${sub.id?c}" class="btn btn-secondary sm" style="padding: 6px 14px; font-size: 13px;">
                                        ${i.t("curator.submissions.check")}
                                    </a>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <@pg.pager page=page url="/curator/submissions" extra="status=" + selectedStatus.name() + "&"/>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 16px; color: var(--color-muted); margin-bottom: 0;">
                        ${i.t("curator.submissions.empty", i.t("curator.review.status." + selectedStatus.name()))}
                    </p>
                </div>
            </#if>
        </div>
    </section>
</@l.main>