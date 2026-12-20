<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>
<#import "macros/pagination.ftlh" as pg>

<#assign statusTag = {"PENDING":"tag--warning","PAID":"tag--success","REFUNDED":"tag--danger"}>

<@c.cabinet title=c.t("cabinet.menu.orders") active="orders" redesign=true>

    <#if orderCreated??>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-bag-check"></i>
            <span>${c.t("cabinet.orders.created")}</span>
        </div>
    </#if>
    <#if paymentSuccess??>
        <div class="be-alert be-alert--success mb-3" role="status">
            <i class="bi bi-check-circle"></i>
            <span>${c.t(paymentSuccess)}</span>
        </div>
    </#if>
    <#if paymentInfo??>
        <div class="be-alert be-alert--info mb-3" role="status">
            <i class="bi bi-hourglass-split"></i>
            <span>${c.t(paymentInfo)}</span>
        </div>
    </#if>
    <#if paymentError??>
        <div class="be-alert be-alert--error mb-3" role="alert">
            <i class="bi bi-exclamation-circle"></i>
            <span>${c.t(paymentError)}</span>
        </div>
    </#if>

    <#if orders?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("cabinet.orders.course")}</th>
                    <th>${c.t("cabinet.orders.amount")}</th>
                    <th>${c.t("cabinet.orders.status")}</th>
                    <th>${c.t("cabinet.orders.date")}</th>
                    <th>${c.t("cabinet.orders.access")}</th>
                </tr>
                </thead>
                <tbody>
                <#list orders as order>
                    <#assign status = order.status?string>
                    <tr>
                        <td data-label="${c.t("cabinet.orders.course")}" class="fw-bold">
                            <#if order.course??>${order.course.title}<#elseif order.product??><a href="/products/${order.product.id?c}" class="text-reset">${order.product.title}</a><small class="d-block text-secondary fw-normal">${c.t("products.type." + order.product.productType?string)}</small></#if>
                        </td>                        <td data-label="${c.t("cabinet.orders.amount")}" class="text-nowrap">${f.money(order.amount, order.currency)}</td>
                        <td data-label="${c.t("cabinet.orders.status")}">
                            <span class="tag ${statusTag[status]!""}">${c.t("cabinet.order.status." + status)}</span>
                        </td>
                        <td data-label="${c.t("cabinet.orders.date")}" class="text-secondary text-nowrap">${f.dateTime(order.createdAt)}</td>
                        <td data-label="${c.t("cabinet.orders.access")}" class="text-nowrap">
                            <div>
                            <#if status == "PAID" && order.course?? && accessEndDates[order.course.id?c]??>
                                ${f.date(accessEndDates[order.course.id?c])}
                            <#elseif status == "PAID" && order.product?? && order.product.fileUrl?has_content>
                                <a href="/cabinet/products/${order.product.id?c}/download"><i class="bi bi-download me-1"></i>${c.t("cabinet.materials.download")}</a>
                            <#elseif status == "PENDING" && (freedomPayEnabled!false)>
                                <form method="post" action="/cabinet/orders/${order.id?c}/pay" class="m-0">
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="btn btn-primary btn-sm">
                                        <i class="bi bi-credit-card me-1"></i>${c.t("cabinet.orders.pay")}
                                    </button>
                                </form>
                            <#else>
                                —
                            </#if>
                            <#if refundRequests?? && refundRequests[order.id?c]??>
                                <#assign refund = refundRequests[order.id?c]>
                                <a href="/cabinet/orders/${order.id?c}/refund" class="d-block small mt-1 text-wrap">${c.t("cabinet.refund.inList." + refund.status)}</a>
                            <#elseif status == "PAID">
                                <a href="/cabinet/orders/${order.id?c}/refund" class="d-block small mt-1 text-wrap text-secondary"><i class="bi bi-arrow-counterclockwise me-1"></i>${c.t("cabinet.refund.request")}</a>
                            </#if>
                            </div>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
        <@pg.bePager page=page url="/cabinet/orders"/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-bag"></i></div>
            <h3 class="h4">${c.t("cabinet.orders.empty")}</h3>
            <a href="/courses" class="btn btn-primary">${c.t("cabinet.courses.browse")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
