<#import "macros/cabinet.ftlh" as c>

<@c.cabinet title="Мои покупки" active="orders">

    <#if orderCreated??>
        <div class="alert alert--success">
            ${orderCreated}
        </div>
    </#if>

    <#if orders?has_content>
        <div class="card">
            <table style="width: 100%; border-collapse: collapse; text-align: left;">
                <thead>
                <tr style="border-bottom: 2px solid var(--line);">
                    <th style="padding: 12px 8px;">Курс</th>
                    <th style="padding: 12px 8px;">Сумма</th>
                    <th style="padding: 12px 8px;">Статус</th>
                    <th style="padding: 12px 8px;">Дата заказа</th>
                    <th style="padding: 12px 8px;">Доступ до</th>
                </tr>
                </thead>
                <tbody>
                <#list orders as order>
                    <tr style="border-bottom: 1px solid var(--line);">
                        <td style="padding: 14px 8px; font-weight: 600;">
                            ${order.course.title}
                        </td>
                        <td style="padding: 14px 8px;">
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
                            ${order.createdAt.format('dd.MM.yyyy HH:mm')}
                        </td>
                        <td style="padding: 14px 8px;">
                            <#if order.status == "PAID" && accessEndDates[order.course.id?string]??>
                                ${accessEndDates[order.course.id?string].format('dd.MM.yyyy')}
                            <#elseif order.status == "PAID" && accessEndDates[order.course.id]??>
                                ${accessEndDates[order.course.id].format('dd.MM.yyyy')}
                            <#else>
                                —
                            </#if>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
    <#else>
        <div class="card" style="text-align: center; padding: 48px 20px;">
            <p style="font-size: 18px; margin-bottom: 20px; color: var(--color-muted);">
                У вас пока нет покупок
            </p>
            <a href="/courses" class="btn btn--primary">Посмотреть программы</a>
        </div>
    </#if>

</@c.cabinet>