<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>

<@l.main title="Управление заказами">
    <section class="section">
        <div class="wrap">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
                <h1 class="h2" style="margin-bottom: 0;">Все заказы</h1>
                <span class="muted">Панель администратора</span>
            </div>

            <#if orderPaidSuccess??>
                <div class="alert alert--success" style="margin-bottom: 20px;">
                    ${orderPaidSuccess}
                </div>
            </#if>

            <#if orders?has_content>
                <div class="card" style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse; text-align: left;">
                        <thead>
                        <tr style="border-bottom: 2px solid var(--line);">
                            <th style="padding: 12px 8px;">ID</th>
                            <th style="padding: 12px 8px;">Ученик</th>
                            <th style="padding: 12px 8px;">Email</th>
                            <th style="padding: 12px 8px;">Курс</th>
                            <th style="padding: 12px 8px;">Сумма</th>
                            <th style="padding: 12px 8px;">Статус</th>
                            <th style="padding: 12px 8px;">Дата заказа</th>
                            <th style="padding: 12px 8px; text-align: right;">Действие</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list orders as order>
                            <tr style="border-bottom: 1px solid var(--line);">
                                <td style="padding: 14px 8px; color: var(--color-muted);">#${order.id}</td>
                                <td style="padding: 14px 8px; font-weight: 600;">
                                    ${order.user.firstName} ${order.user.lastName}
                                </td>
                                <td style="padding: 14px 8px;">${order.user.email}</td>
                                <td style="padding: 14px 8px;">${order.course.title}</td>
                                <td style="padding: 14px 8px; font-weight: 600;">
                                    ${order.amount} ${order.currency}
                                </td>
                                <td style="padding: 14px 8px;">
                                    <#if order.status == "PENDING">
                                        <span style="color: var(--amber); font-weight: 600;">Ожидает оплаты</span>
                                    <#elseif order.status == "PAID">
                                        <span style="color: var(--moss); font-weight: 600;">Оплачен</span>
                                    <#elseif order.status == "CANCELLED">
                                        <span style="color: var(--color-muted);">Отменён</span>
                                    <#elseif order.status == "REFUNDED">
                                        <span style="color: #C62828;">Возврат</span>
                                    <#else>
                                        ${order.status}
                                    </#if>
                                </td>
                                <td style="padding: 14px 8px; color: var(--color-muted);">
                                    ${f.dateTime(order.createdAt)}
                                </td>
                                <td style="padding: 14px 8px; text-align: right;">
                                    <#if order.status == "PENDING">
                                        <form method="post" action="/admin/orders/${order.id}/paid" style="margin: 0; display: inline-block;">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <button type="submit" class="btn btn--primary" style="padding: 6px 14px; font-size: 13px;">
                                                Отметить оплаченным
                                            </button>
                                        </form>
                                    <#else>
                                        <span style="color: var(--color-muted); font-size: 13px;">—</span>
                                    </#if>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 18px; color: var(--color-muted);">В системе пока нет заказов</p>
                </div>
            </#if>
        </div>
    </section>
</@l.main>