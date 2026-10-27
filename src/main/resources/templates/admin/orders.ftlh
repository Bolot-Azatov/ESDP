<#import "../macros/admin.ftlh" as a>
<#import "../macros/format.ftlh" as f>

<@a.admin title="Управление заказами" active="orders">
    <section class="section">
        <div class="wrap">

            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
                <h2 class="h2" style="margin-bottom: 0;">Все заказы</h2>
                <span class="muted">Панель администратора</span>
            </div>

            <#if orderPaidSuccess??>
                <div class="alert alert--success" style="margin-bottom: 20px;">
                    ${orderPaidSuccess}
                </div>
            </#if>

            <#if orders?has_content>
                <div class="card admin-table-wrap">
                    <table class="admin-table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Ученик</th>
                            <th>Email</th>
                            <th>Курс</th>
                            <th>Сумма</th>
                            <th>Статус</th>
                            <th>Дата заказа</th>
                            <th>Действие</th>
                        </tr>
                        </thead>

                        <tbody>
                        <#list orders as order>
                            <tr>
                                <td style="color: var(--color-muted);">
                                    #${order.id}
                                </td>

                                <td style="font-weight: 600;">
                                    ${order.user.firstName} ${order.user.lastName}
                                </td>

                                <td>
                                    ${order.user.email}
                                </td>

                                <td>
                                    ${order.course.title}
                                </td>

                                <td style="font-weight: 600;">
                                    ${order.amount} ${order.currency}
                                </td>

                                <td>
                                    <#if order.status == "PENDING">
                                        <span style="color: var(--amber); font-weight: 600;">
                                            Ожидает оплаты
                                        </span>
                                    <#elseif order.status == "PAID">
                                        <span style="color: var(--moss); font-weight: 600;">
                                            Оплачен
                                        </span>
                                    <#elseif order.status == "CANCELLED">
                                        <span style="color: var(--color-muted);">
                                            Отменён
                                        </span>
                                    <#elseif order.status == "REFUNDED">
                                        <span style="color: #C62828;">
                                            Возврат
                                        </span>
                                    <#else>
                                        ${order.status}
                                    </#if>
                                </td>

                                <td style="color: var(--color-muted);">
                                    ${f.dateTime(order.createdAt)}
                                </td>

                                <td style="text-align: right;">
                                    <#if order.status == "PENDING">
                                        <form method="post"
                                              action="/admin/orders/${order.id}/paid"
                                              style="margin: 0; display: inline-block;">

                                            <#if _csrf??>
                                                <input type="hidden"
                                                       name="${_csrf.parameterName}"
                                                       value="${_csrf.token}"/>
                                            </#if>

                                            <button type="submit"
                                                    class="btn btn--primary"
                                                    style="padding: 6px 14px; font-size: 13px;">
                                                Отметить оплаченным
                                            </button>
                                        </form>
                                    <#else>
                                        <span style="color: var(--color-muted); font-size: 13px;">
                                            —
                                        </span>
                                    </#if>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 48px 20px;">
                    <p style="font-size: 18px; color: var(--color-muted);">
                        В системе пока нет заказов
                    </p>
                </div>
            </#if>

        </div>
    </section>
</@a.admin>
