<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/admin.ftlh" as a>

<#assign orderTitle = c.t("admin.order.title", order.id?c)>
<#assign crumbs = [
{"label": c.t("admin.menu.orders"), "url": "/admin/orders"},
{"label": orderTitle, "url": ""}
]>

<@a.admin title=orderTitle
active="orders"
crumbs=crumbs
topActionUrl="/admin/orders"
topActionLabel=c.t("admin.menu.orders")
topActionIcon="bi-arrow-left">

    <#if orderRefundSuccess??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${orderRefundSuccess}</span>
        </div>
    </#if>
    <#if orderError??>
        <div class="be-alert be-alert--error mb-3">
            <i class="bi bi-exclamation-triangle"></i>
            <span>${orderError}</span>
        </div>
    </#if>

    <section class="panel mb-3">
        <div class="row g-3">
            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block">${c.t("admin.student")}</small>
                    <b>${order.user.firstName} ${order.user.lastName}</b>
                    <small class="d-block text-secondary">${order.user.email}</small>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <#if order.course??>
                        <small class="text-secondary fw-bold d-block">${c.t("admin.orders.itemType.course")}</small>
                        <b>${order.course.title}</b>
                    <#elseif order.product??>
                        <small class="text-secondary fw-bold d-block">${c.t("admin.orders.itemType.product")} · ${c.t("admin.products.type." + order.product.productType)}</small>
                        <b>${order.product.title}</b>
                    </#if>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block">${c.t("admin.amount")}</small>
                    <b class="fs-5">${f.money(order.amount, order.currency)}</b>
                </div>
            </div>

            <div class="col-sm-6 col-xl-3">
                <div class="panel panel--soft p-3 h-100">
                    <small class="text-secondary fw-bold d-block mb-1">${c.t("admin.status")}</small>
                    <#if order.status == "PENDING">
                        <span class="tag tag--warning">${f.label(order.status)}</span>
                    <#elseif order.status == "PAID">
                        <span class="tag tag--success">${f.label(order.status)}</span>
                    <#elseif order.status == "CANCELLED">
                        <span class="tag">${f.label(order.status)}</span>
                    <#elseif order.status == "REFUNDED">
                        <span class="tag tag--danger">${f.label(order.status)}</span>
                    <#else>
                        <span class="tag">${order.status}</span>
                    </#if>
                    <small class="d-block text-secondary mt-2">${c.t("admin.order.created", f.dateTime(order.createdAt))}</small>
                </div>
            </div>
        </div>
    </section>

    <#if order.status == "PAID">
        <section class="panel mb-3">
            <h2 class="panel__title">${c.t("admin.order.refund.title")}</h2>
            <p class="text-secondary small">${c.t("admin.order.refund.hint")}</p>
            <form method="post" action="/admin/orders/${order.id?c}/refund" class="row g-3 align-items-end">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>
                <div class="col-sm-4">
                    <label class="form-label req" for="refundAmount">${c.t("admin.order.refund.amount")}</label>
                    <input class="form-control" id="refundAmount" name="amount" type="number" step="0.01" min="0.01"
                           max="${order.amount?c}" value="${order.amount?c}" required>
                </div>
                <div class="col-sm-8">
                    <label class="form-label req" for="refundReason">${c.t("admin.order.refund.reason")}</label>
                    <input class="form-control" id="refundReason" name="reason" maxlength="300" required>
                </div>
                <div class="col-12">
                    <button type="submit" class="btn btn-danger">
                        <i class="bi bi-arrow-counterclockwise me-1"></i>${c.t("admin.order.refund.button")}
                    </button>
                </div>
            </form>
        </section>
    </#if>

    <#if order.status == "REFUNDED" && order.refundAmount??>
        <section class="panel mb-3">
            <h2 class="panel__title">${c.t("admin.order.refund.done")}</h2>
            <p class="mb-1">${c.t("admin.order.refund.amount")}: <b>${f.money(order.refundAmount, order.currency)}</b></p>
            <#if order.refundedAt??>
                <p class="mb-1">${c.t("admin.order.refund.date")}: ${f.dateTime(order.refundedAt)}</p>
            </#if>
            <#if order.refundReason?has_content>
                <p class="mb-0">${c.t("admin.order.refund.reason")}: ${order.refundReason}</p>
            </#if>
        </section>
    </#if>

    <section class="panel">
        <h2 class="panel__title">${c.t("admin.order.subtitle")}</h2>

        <#if events?has_content>
            <ul class="timeline">
                <#list events as event>
                    <#assign act = event.action.name()>
                    <#assign dotClass = (act == "CREATED")?then("timeline__dot--blue", (act == "CANCELLED" || act == "REFUNDED")?then("timeline__dot--red", "timeline__dot--green"))>
                    <#assign iconClass = (act == "CREATED")?then("bi-plus-lg", (act == "PAID")?then("bi-check-lg", (act == "ACCESS_GRANTED")?then("bi-key", (act == "REFUNDED")?then("bi-arrow-counterclockwise", "bi-x-lg"))))>
                    <li>
                        <span class="timeline__dot ${dotClass}">
                            <i class="bi ${iconClass}"></i>
                        </span>
                        <div class="min-w-0">
                            <div>
                                <b>${f.label(event.action)}</b>
                                <#if event.oldStatus?? || event.newStatus??>
                                    <span class="tag ms-1">
                                        <#if event.oldStatus??>${f.label(event.oldStatus)}<#else>—</#if>
                                        →
                                        <#if event.newStatus??>${f.label(event.newStatus)}<#else>—</#if>
                                    </span>
                                </#if>
                            </div>
                            <small class="mt-1">
                                ${f.dateTime(event.createdAt)} ·
                                <#if event.actor??>
                                    ${event.actor.firstName} ${event.actor.lastName}, ${event.actor.email}
                                <#else>
                                    ${c.t("admin.order.system")}
                                </#if>
                            </small>
                            <#if event.comment?has_content>
                                <div class="small mt-1">${event.comment}</div>
                            </#if>
                        </div>
                    </li>
                </#list>
            </ul>
        <#else>
            <p class="text-secondary mb-0">${c.t("admin.order.empty")}</p>
        </#if>
    </section>

</@a.admin>