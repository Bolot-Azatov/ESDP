<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>

<#assign refundTag = {"NEW":"tag--warning","APPROVED":"tag--success","REJECTED":"tag--danger"}>
<#assign orderTag = {"PENDING":"tag--warning","PAID":"tag--success","REFUNDED":"tag--danger"}>
<#assign order = refund.order>
<#assign pageHeading = c.t("admin.refund.title", refund.id?c)>
<#assign crumbs = [
{"label": c.t("admin.refunds.pageTitle"), "url": "/admin/refund-requests"},
{"label": pageHeading, "url": ""}
]>

<@a.admin title=pageHeading
active="refunds"
crumbs=crumbs
topActionUrl="/admin/refund-requests"
topActionLabel=c.t("admin.refunds.pageTitle")
topActionIcon="bi-arrow-left">

    <#if refundReviewed??>
        <div class="be-alert be-alert--success mb-3" role="status">
            <i class="bi bi-check-circle"></i>
            <span>${c.t(refundReviewed)}</span>
        </div>
    </#if>
    <#if refundReviewError??>
        <div class="be-alert be-alert--error mb-3" role="alert">
            <i class="bi bi-exclamation-triangle"></i>
            <span>${c.t(refundReviewError)}</span>
        </div>
    </#if>

    <section class="panel mb-3">
        <div class="row g-3">
            <div class="col-sm-6 col-xl-4">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block">${c.t("admin.student")}</small>
                    <b>${refund.user.firstName} ${refund.user.lastName}</b>
                    <small class="d-block text-secondary">${refund.user.email}</small>
                </div>
            </div>
            <div class="col-sm-6 col-xl-4">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block">${c.t("admin.refund.order", order.id?c)}</small>
                    <b><#if order.course??>${order.course.title}<#elseif order.product??>${order.product.title}</#if></b>
                    <small class="d-block text-secondary">
                        ${f.money(order.amount, order.currency)} ·
                        <span class="tag ${orderTag[order.status?string]!""}">${f.label(order.status)}</span>
                    </small>
                    <#if order.paidAt??>
                        <small class="d-block text-secondary mt-1">${c.t("admin.refund.paidAt", f.dateTime(order.paidAt))}</small>
                    </#if>
                </div>
            </div>
            <div class="col-sm-12 col-xl-4">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block mb-1">${c.t("admin.status")}</small>
                    <span class="tag ${refundTag[refund.status?string]!""}">${c.t("admin.refunds.status." + refund.status)}</span>
                    <small class="d-block text-secondary mt-2">${c.t("admin.refund.createdAt", f.dateTime(refund.createdAt))}</small>
                    <#if refund.reviewedAt??>
                        <small class="d-block text-secondary">${c.t("admin.refund.reviewedAt", f.dateTime(refund.reviewedAt))}<#if refund.reviewedBy??> · ${refund.reviewedBy.firstName} ${refund.reviewedBy.lastName}</#if></small>
                    </#if>
                </div>
            </div>
        </div>
    </section>

    <div class="row g-3 mb-3">
        <div class="col-lg-7">
            <section class="panel h-100">
                <h2 class="panel__title">${c.t("admin.refund.reason")}</h2>
                <p class="mb-0" style="white-space: pre-line">${refund.reason}</p>
            </section>
        </div>
        <div class="col-lg-5">
            <section class="panel h-100">
                <h2 class="panel__title">${c.t("admin.refund.grace.title")}</h2>
                <p class="text-secondary small">${c.t("admin.refund.grace.hint", grace.graceDays, grace.graceProgressPercent)}</p>
                <ul class="list-unstyled mb-3">
                    <li class="mb-1">
                        <i class="bi <#if grace.daysOk>bi-check-circle-fill text-success<#else>bi-x-circle-fill text-danger</#if> me-1"></i>
                        ${c.t("admin.refund.grace.days", grace.daysSincePayment?c, grace.graceDays)}
                    </li>
                    <li>
                        <#if grace.progressPercent??>
                            <i class="bi <#if grace.progressOk>bi-check-circle-fill text-success<#else>bi-x-circle-fill text-danger</#if> me-1"></i>
                            ${c.t("admin.refund.grace.progress", grace.progressPercent?c, grace.graceProgressPercent)}
                        <#else>
                            <i class="bi bi-dash-circle text-secondary me-1"></i>
                            ${c.t("admin.refund.grace.progressNa")}
                        </#if>
                    </li>
                </ul>
                <#if grace.withinGrace>
                    <span class="tag tag--success">${c.t("admin.refund.grace.yes")}</span>
                <#else>
                    <span class="tag tag--warning">${c.t("admin.refund.grace.no")}</span>
                </#if>
            </section>
        </div>
    </div>

    <#if refund.status == "NEW">
        <section class="panel mb-3">
            <h2 class="panel__title">${c.t("admin.refund.decision")}</h2>
            <form method="post" action="/admin/refund-requests/${refund.id?c}/approve" data-single-submit>
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <label class="form-label" for="refundComment">${c.t("admin.refund.comment")}</label>
                <textarea class="form-control<#if refundReviewError??> is-invalid</#if>" id="refundComment" name="comment"
                          rows="4" maxlength="2000">${refundComment!''}</textarea>
                <div class="form-text mb-3">${c.t("admin.refund.commentHint")}</div>
                <div class="d-flex flex-wrap gap-2">
                    <button type="submit" class="btn btn-primary">
                        <i class="bi bi-check-lg me-1"></i>${c.t("admin.refund.approve")}
                    </button>
                    <button type="submit" class="btn btn-outline-danger" formaction="/admin/refund-requests/${refund.id?c}/reject">
                        <i class="bi bi-x-lg me-1"></i>${c.t("admin.refund.reject")}
                    </button>
                </div>
            </form>
        </section>
    <#else>
        <section class="panel mb-3">
            <h2 class="panel__title">${c.t("admin.refund.comment")}</h2>
            <p class="mb-0" style="white-space: pre-line"><#if refund.adminComment?has_content>${refund.adminComment}<#else><span class="text-secondary">${c.t("admin.refund.noComment")}</span></#if></p>
        </section>
    </#if>

    <div class="d-flex flex-wrap gap-2 mb-3">
        <#if refund.status == "APPROVED" && order.status == "PAID">
            <a href="/admin/orders/${order.id?c}" class="btn btn-primary"><i class="bi bi-arrow-counterclockwise me-1"></i>${c.t("admin.refund.goToRefund")}</a>
        <#else>
            <a href="/admin/orders/${order.id?c}" class="btn btn-outline-primary"><i class="bi bi-receipt me-1"></i>${c.t("admin.refund.openOrder")}</a>
        </#if>
    </div>

    <#if (history?size > 1)>
        <section class="panel">
            <h2 class="panel__title">${c.t("admin.refund.otherRequests")}</h2>
            <ul class="list-unstyled mb-0">
                <#list history as h>
                    <#if h.id != refund.id>
                        <li class="mb-1">
                            <a href="/admin/refund-requests/${h.id?c}">#${h.id?c}</a>
                            · ${f.dateTime(h.createdAt)}
                            · <span class="tag ${refundTag[h.status?string]!""}">${c.t("admin.refunds.status." + h.status)}</span>
                        </li>
                    </#if>
                </#list>
            </ul>
        </section>
    </#if>

</@a.admin>
