<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<#assign refundTag = {"NEW":"tag--warning","APPROVED":"tag--success","REJECTED":"tag--danger"}>
<#assign orderTag = {"PENDING":"tag--warning","PAID":"tag--success","REFUNDED":"tag--danger"}>
<#assign orderStatus = order.status?string>

<@c.cabinet title=c.t("cabinet.refund.title", order.id?c) active="orders" redesign=true>

    <a href="/cabinet/orders" class="cab-top__link mb-3 d-inline-flex"><i class="bi bi-arrow-left"></i> ${c.t("cabinet.refund.back")}</a>

    <#if refundSent??>
        <div class="be-alert be-alert--success mb-3" role="status">
            <i class="bi bi-check-circle"></i>
            <span>${c.t("cabinet.refund.sent")}</span>
        </div>
    </#if>
    <#if refundError??>
        <div class="be-alert be-alert--error mb-3" role="alert">
            <i class="bi bi-exclamation-circle"></i>
            <span>${c.t(refundError)}</span>
        </div>
    </#if>

    <section class="panel mb-3">
        <div class="row g-3">
            <div class="col-md-6">
                <small class="text-secondary fw-bold d-block">${c.t("cabinet.orders.course")}</small>
                <b><#if order.course??>${order.course.title}<#elseif order.product??>${order.product.title}</#if></b>
            </div>
            <div class="col-6 col-md-3">
                <small class="text-secondary fw-bold d-block">${c.t("cabinet.orders.amount")}</small>
                <b>${f.money(order.amount, order.currency)}</b>
            </div>
            <div class="col-6 col-md-3">
                <small class="text-secondary fw-bold d-block mb-1">${c.t("cabinet.orders.status")}</small>
                <span class="tag ${orderTag[orderStatus]!""}">${c.t("cabinet.order.status." + orderStatus)}</span>
                <#if order.paidAt??>
                    <small class="d-block text-secondary mt-1">${c.t("cabinet.refund.paidAt", f.dateTime(order.paidAt))}</small>
                </#if>
            </div>
        </div>
    </section>

    <#if canRequest>
        <section class="panel mb-3">
            <h2 class="h5 mb-1">${c.t("cabinet.refund.formTitle")}</h2>
            <p class="text-secondary small">${c.t("cabinet.refund.formHint")} <a href="/legal/offer">${c.t("cabinet.refund.terms")}</a></p>
            <form method="post" action="/cabinet/orders/${order.id?c}/refund" data-single-submit>
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <div class="form-floating mb-3">
                    <textarea class="form-control<#if refundError??> is-invalid</#if>" id="refundReason" name="reason"
                              placeholder="x" style="height:140px" maxlength="2000" required>${refundReason!''}</textarea>
                    <label for="refundReason">${c.t("cabinet.refund.reason")}</label>
                </div>
                <button type="submit" class="btn btn-primary">
                    <i class="bi bi-send me-1"></i>${c.t("cabinet.refund.send")}
                </button>
            </form>
        </section>
    <#elseif orderStatus == "REFUNDED">
        <div class="be-alert be-alert--info mb-3"><i class="bi bi-info-circle"></i><span>${c.t("cabinet.refund.refunded")}</span></div>
    <#elseif orderStatus != "PAID">
        <div class="be-alert be-alert--info mb-3"><i class="bi bi-info-circle"></i><span>${c.t("cabinet.refund.error.notPaid")}</span></div>
    <#else>
        <div class="be-alert be-alert--info mb-3"><i class="bi bi-hourglass-split"></i><span>${c.t("cabinet.refund.error.active")}</span></div>
    </#if>

    <#if requests?has_content>
        <h2 class="h5 mb-3">${c.t("cabinet.refund.history")}</h2>
        <#list requests as r>
            <section class="panel mb-3">
                <div class="d-flex flex-wrap align-items-center gap-2 mb-2">
                    <span class="tag ${refundTag[r.status?string]!""}">${c.t("cabinet.refund.status." + r.status)}</span>
                    <span class="text-secondary small">${f.dateTime(r.createdAt)}</span>
                </div>
                <p class="mb-2" style="white-space: pre-line">${r.reason}</p>
                <#if r.adminComment?has_content>
                    <div class="panel panel--soft p-3">
                        <small class="text-secondary fw-bold d-block">${c.t("cabinet.refund.adminComment")}</small>
                        <span style="white-space: pre-line">${r.adminComment}</span>
                    </div>
                </#if>
            </section>
        </#list>
    </#if>

</@c.cabinet>
