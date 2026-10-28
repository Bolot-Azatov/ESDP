<#import "../layout.ftlh" as l>

<@l.main title="Админка">

    <section class="section">
        <div class="wrap">

            <span class="eyebrow">Администрирование</span>

            <h1 class="h2">Обзор школы</h1>

            <div class="grid"
                 style="grid-template-columns:
                        repeat(auto-fit, minmax(min(100%, 220px), 1fr));
                        margin-top: 24px;">

                <div class="card">
                    <p class="muted">Всего пользователей</p>
                    <h2>${stats.totalUsers?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">Учеников</p>
                    <h2>${stats.totalStudents?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">Ожидают оплаты</p>
                    <h2>${stats.pendingOrders?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">Оплачено заказов</p>
                    <h2>${stats.paidOrders?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">Активных доступов</p>
                    <h2>${stats.activeEnrollments?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">Обращений за 7 дней</p>
                    <h2>${stats.feedbackLast7Days?c}</h2>
                </div>

            </div>

            <div class="card" style="margin-top: 24px;">

                <h2>Выручка по оплаченным заказам</h2>

                <#if stats.revenueByCurrency?has_content>

                    <div class="grid"
                         style="grid-template-columns:
                                repeat(auto-fit, minmax(180px, 1fr));">

                        <#list stats.revenueByCurrency?keys as currency>

                            <div class="tile">
                                <span>${currency}</span>
                                <h2>
                                    ${stats.revenueByCurrency[currency]?string["0.00"]}
                                </h2>
                            </div>

                        </#list>

                    </div>

                <#else>

                    <p class="muted">
                        Оплаченных заказов пока нет
                    </p>

                </#if>

            </div>

        </div>
    </section>

</@l.main>
