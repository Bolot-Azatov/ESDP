<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>

<@cur.curator title=sub.itemTitle active="submissions" back="/curator/submissions" backLabel=i.t("curator.submission.back") css=["content.css"]>

    <#if reviewError??>
        <div class="be-alert be-alert--error mb-3" role="alert"><i class="bi bi-exclamation-circle"></i><span>${reviewError}</span></div>
    </#if>

    <p class="text-secondary mt-n2 mb-3">${sub.courseTitle} · ${i.t("curator.submissions.module", sub.moduleNumber, sub.moduleTitle)}</p>

    <div class="review">
        <div class="d-grid gap-3">
            <section class="panel">
                <div class="meta-row">
                    <div>
                        <small>${i.t("curator.submission.student")}</small>
                        <b>${sub.studentName}</b><br>
                        <#if sub.enrollmentId??>
                            <a href="/curator/students/${sub.enrollmentId?c}" class="small text-decoration-none">${sub.studentEmail}</a>
                        <#else>
                            <span class="small">${sub.studentEmail}</span>
                        </#if>
                    </div>
                    <div><small>${i.t("curator.submission.sentAt")}</small><b>${f.dateTime(sub.createdAt)}</b></div>
                    <div><small>${i.t("curator.submission.status")}</small><@cur.reviewTag sub.status/></div>
                </div>
            </section>

            <section class="panel panel--soft">
                <div class="section-label">${i.t("curator.submission.condition")}</div>
                <#if (taskConditionHtml!'')?has_content>
                    <div class="task-box content" data-zoomable>${taskConditionHtml?no_esc}</div>
                <#else>
                    <div class="task-box">${sub.taskCondition}</div>
                </#if>
            </section>

            <section class="panel">
                <div class="section-label">${i.t("curator.submission.answer")}</div>
                <div class="answer-box">${sub.studentAnswer!""}</div>
            </section>

            <#if sub.reviewedAt??>
                <section class="panel">
                    <div class="section-label">${i.t("curator.submission.currentReview")}</div>
                    <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                        <@cur.reviewTag sub.status/>
                        <span class="text-secondary small"><i class="bi bi-clock me-1"></i>${i.t("curator.submission.reviewedAt", f.dateTime(sub.reviewedAt))}</span>
                    </div>
                    <#if sub.curatorFeedback?has_content>
                        <div class="review-current">${sub.curatorFeedback}</div>
                    <#else>
                        <p class="text-secondary mb-0">${i.t("curator.submission.noComment")}</p>
                    </#if>
                </section>
            </#if>
        </div>

        <aside class="review__aside">
            <form class="panel" method="post" action="/curator/submissions/${sub.id?c}/review" id="reviewForm" novalidate>
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <h2 class="h5 mb-1">${i.t("curator.submission.decision")}</h2>
                <p class="text-secondary small">${i.t("curator.submission.hint")}</p>

                <div class="section-label">${i.t("curator.submission.chips")}</div>
                <div class="quick-chips">
                    <#list 1..3 as n>
                        <button type="button" data-chip="${i.t("curator.submission.chip" + n + ".text")}">${i.t("curator.submission.chip" + n)}</button>
                    </#list>
                </div>

                <div class="form-floating mb-3">
                    <textarea class="form-control<#if reviewError??> is-invalid</#if>" id="feedback" name="feedback" placeholder="${i.t("curator.submission.placeholder")}" style="height:170px">${sub.curatorFeedback!''}</textarea>
                    <label for="feedback">${i.t("curator.submission.comment")}</label>
                    <div class="invalid-feedback">${i.t("curator.submission.feedbackRequired")}</div>
                </div>

                <div class="d-grid gap-2">
                    <button type="submit" name="decision" value="APPROVED" class="btn btn-primary"><i class="bi bi-check-lg me-1"></i> ${i.t("curator.submission.approve")}</button>
                    <button type="submit" name="decision" value="REVISION_NEEDED" class="btn btn-outline-primary btn-revise"><i class="bi bi-arrow-counterclockwise me-1"></i> ${i.t("curator.submission.revise")}</button>
                    <a href="/curator/submissions" class="btn btn-link text-secondary text-decoration-none">${i.t("curator.submission.cancel")}</a>
                </div>
            </form>
        </aside>
    </div>

</@cur.curator>
