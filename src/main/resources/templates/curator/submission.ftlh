<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>

<@l.main title=i.t("curator.submission.pageTitle", sub.itemTitle)>
    <link rel="stylesheet" href="/css/content.css">

    <section class="section">
        <div class="wrap" style="max-width: 860px;">
            <div style="margin-bottom: 20px;">
                <a href="/curator/submissions" class="btn btn-secondary sm">${i.t("curator.submission.back")}</a>
            </div>

            <div class="adm-head" style="margin-bottom: 24px;">
                <div>
                    <span class="eyebrow">${i.t("curator.submission.title")}</span>
                    <h1 class="h2" style="margin-bottom: 4px;">${sub.itemTitle}</h1>
                    <p class="muted" style="margin: 0;">${sub.courseTitle} · ${i.t("curator.submissions.module", sub.moduleNumber, sub.moduleTitle)}</p>
                </div>
            </div>

            <#if reviewError??>
                <div class="alert alert--error" style="margin-bottom: 20px;">
                    ${reviewError}
                </div>
            </#if>

            <!-- Карточка с данными ученика -->
            <div class="card" style="margin-bottom: 20px; padding: 20px;">
                <div style="display: flex; flex-wrap: wrap; justify-content: space-between; gap: 16px;">
                    <div>
                        <span style="font-size: 13px; color: var(--color-muted); display: block;">${i.t("curator.submission.student")}</span>
                        <b>${sub.studentName}</b> (${sub.studentEmail})
                    </div>
                    <div>
                        <span style="font-size: 13px; color: var(--color-muted); display: block;">${i.t("curator.submission.sentAt")}</span>
                        ${f.dateTime(sub.createdAt)}
                    </div>
                    <div>
                        <span style="font-size: 13px; color: var(--color-muted); display: block;">${i.t("curator.submission.status")}</span>
                        <#if sub.status == "SUBMITTED">
                            <span class="tag" style="background: var(--mint); color: var(--moss); font-weight: 600;">${i.t("curator.review.status.SUBMITTED")}</span>
                        <#elseif sub.status == "REVISION_NEEDED">
                            <span class="tag" style="background: #FCEBD0; color: #9A5B00; font-weight: 600;">${i.t("curator.review.status.REVISION_NEEDED")}</span>
                        <#elseif sub.status == "APPROVED">
                            <span class="tag" style="background: var(--moss); color: var(--w); font-weight: 600;">${i.t("curator.review.status.APPROVED")}</span>
                        <#else>
                            <span class="tag">${i.t("curator.review.status." + sub.status)}</span>
                        </#if>
                    </div>
                </div>
            </div>

            <!-- Текст задания -->
            <div class="card" style="margin-bottom: 20px; padding: 24px; background: var(--bg);">
                <h3 style="margin-bottom: 12px; font-size: 16px; color: var(--mut); text-transform: uppercase; letter-spacing: 0.05em;">
                    ${i.t("curator.submission.condition")}
                </h3>
                <div class="content" style="font-size: 16px; line-height: 1.6;">
                    <#if (taskConditionHtml!'')?has_content>
                        ${taskConditionHtml?no_esc}
                    <#else>
                        ${sub.taskCondition}
                    </#if>
                </div>
            </div>

            <!-- Ответ ученика -->
            <div class="card" style="margin-bottom: 24px; padding: 24px;">
                <h3 style="margin-bottom: 12px; font-size: 16px; color: var(--moss); text-transform: uppercase; letter-spacing: 0.05em;">
                    ${i.t("curator.submission.answer")}
                </h3>
                <div style="font-size: 17px; line-height: 1.7; white-space: pre-line; background: var(--w); border: 1px solid var(--line); padding: 16px; border-radius: 8px;">${sub.studentAnswer}</div>
            </div>

            <!-- Форма проверки куратором -->
            <form method="post" action="/curator/submissions/${sub.id?c}/review" class="card" style="padding: 24px;">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <h3 style="margin-bottom: 8px;">${i.t("curator.submission.decision")}</h3>
                <p class="muted" style="margin-bottom: 16px; font-size: 14px;">
                    ${i.t("curator.submission.hint")}
                </p>

                <label class="field" style="margin-bottom: 20px;">
                    ${i.t("curator.submission.comment")}
                    <textarea class="input" name="feedback" rows="5" placeholder="${i.t("curator.submission.placeholder")}">${sub.curatorFeedback!''}</textarea>
                </label>

                <div style="display: flex; flex-wrap: wrap; gap: 12px; align-items: center;">
                    <button type="submit" name="decision" value="APPROVED" class="btn btn--primary" style="padding: 10px 22px;">
                        ${i.t("curator.submission.approve")}
                    </button>
                    <button type="submit" name="decision" value="REVISION_NEEDED" class="btn btn-secondary" style="padding: 10px 22px; color: #9A5B00; border-color: #E39B2D;">
                        ${i.t("curator.submission.revise")}
                    </button>
                    <a href="/curator/submissions" class="btn btn-secondary" style="margin-left: auto;">${i.t("curator.submission.cancel")}</a>
                </div>
            </form>
        </div>
    </section>
</@l.main>