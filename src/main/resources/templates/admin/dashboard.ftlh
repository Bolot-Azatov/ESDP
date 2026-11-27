<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>

<@a.admin title=c.t("admin.dashboard.pageTitle") pageTitle=c.t("admin.dashboard.title") active="dashboard">

    <div class="row g-3 mb-4">
        <div class="col-sm-6 col-xl-4" data-reveal style="--d:0.00s">
            <a href="/admin/users" class="kpi">
                <div class="kpi__top">
                    <div class="icon-badge"><i class="bi bi-people"></i></div>
                </div>
                <span class="kpi__num" data-count="${stats.totalUsers?c}">${stats.totalUsers?c}</span>
                <span class="kpi__label">${c.t("admin.dashboard.totalUsers")}</span>
            </a>
        </div>

        <div class="col-sm-6 col-xl-4" data-reveal style="--d:0.04s">
            <a href="/admin/users?role=STUDENT" class="kpi">
                <div class="kpi__top">
                    <div class="icon-badge"><i class="bi bi-mortarboard"></i></div>
                </div>
                <span class="kpi__num" data-count="${stats.totalStudents?c}">${stats.totalStudents?c}</span>
                <span class="kpi__label">${c.t("admin.dashboard.students")}</span>
            </a>
        </div>

        <div class="col-sm-6 col-xl-4" data-reveal style="--d:0.08s">
            <a href="/admin/orders?status=PENDING" class="kpi">
                <div class="kpi__top">
                    <div class="icon-badge"><i class="bi bi-hourglass-split"></i></div>
                </div>
                <span class="kpi__num" data-count="${stats.pendingOrders?c}">${stats.pendingOrders?c}</span>
                <span class="kpi__label">${c.t("admin.dashboard.pendingOrders")}</span>
            </a>
        </div>

        <div class="col-sm-6 col-xl-4" data-reveal style="--d:0.12s">
            <a href="/admin/orders?status=PAID" class="kpi">
                <div class="kpi__top">
                    <div class="icon-badge"><i class="bi bi-bag-check"></i></div>
                </div>
                <span class="kpi__num" data-count="${stats.paidOrders?c}">${stats.paidOrders?c}</span>
                <span class="kpi__label">${c.t("admin.dashboard.paidOrders")}</span>
            </a>
        </div>

        <div class="col-sm-6 col-xl-4" data-reveal style="--d:0.16s">
            <a href="/admin/enrollments" class="kpi">
                <div class="kpi__top">
                    <div class="icon-badge"><i class="bi bi-key"></i></div>
                </div>
                <span class="kpi__num" data-count="${stats.activeEnrollments?c}">${stats.activeEnrollments?c}</span>
                <span class="kpi__label">${c.t("admin.dashboard.activeEnrollments")}</span>
            </a>
        </div>

        <div class="col-sm-6 col-xl-4" data-reveal style="--d:0.20s">
            <a href="/admin/feedback" class="kpi">
                <div class="kpi__top">
                    <div class="icon-badge"><i class="bi bi-envelope"></i></div>
                </div>
                <span class="kpi__num" data-count="${stats.feedbackLast7Days?c}">${stats.feedbackLast7Days?c}</span>
                <span class="kpi__label">${c.t("admin.dashboard.feedbackWeek")}</span>
            </a>
        </div>
    </div>

    <div class="row g-3">
        <div class="col-xl-6">
            <section class="panel h-100 d-flex flex-column">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                    <h2 class="panel__title mb-0">${c.t("admin.dashboard.monthRevenue")}</h2>
                    <a href="/admin/stats/revenue" class="btn btn-sm btn-outline-primary">
                        ${c.t("admin.dashboard.revenueDetails")} <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </div>

                <#if monthComparison.currentAmounts?has_content || monthComparison.previousAmounts?has_content>
                    <div class="row g-2">
                        <#list monthComparison.currentAmounts?keys as currency>
                            <div class="col-sm-6">
                                <div class="rev-tile">
                                    <div class="d-flex justify-content-between align-items-center gap-2">
                                        <span class="rev-tile__cur">${currency}</span>
                                        <#if monthComparison.changesPercent[currency]??>
                                            <#assign change = monthComparison.changesPercent[currency]>
                                            <#if change gt 0>
                                                <span class="kpi__delta kpi__delta--up">
                                                    <i class="bi bi-arrow-up-short"></i>+${change?string["0.0"]}%
                                                </span>
                                            <#elseif change lt 0>
                                                <span class="kpi__delta kpi__delta--down">
                                                    <i class="bi bi-arrow-down-short"></i>${change?string["0.0"]}%
                                                </span>
                                            <#else>
                                                <span class="kpi__delta kpi__delta--same">${c.t("admin.dashboard.noChange")}</span>
                                            </#if>
                                        </#if>
                                    </div>
                                    <b class="rev-tile__val">${monthComparison.currentAmounts[currency]?string[",##0.00"]}</b>
                                </div>
                            </div>
                        </#list>

                        <#list monthComparison.previousAmounts?keys as currency>
                            <#if !monthComparison.currentAmounts[currency]??>
                                <div class="col-sm-6">
                                    <div class="rev-tile">
                                        <div class="d-flex justify-content-between align-items-center gap-2">
                                            <span class="rev-tile__cur">${currency}</span>
                                            <span class="kpi__delta kpi__delta--down">
                                                <i class="bi bi-arrow-down-short"></i>-100.0%
                                            </span>
                                        </div>
                                        <b class="rev-tile__val">0.00</b>
                                    </div>
                                </div>
                            </#if>
                        </#list>
                    </div>
                <#else>
                    <div class="be-empty my-auto py-4">
                        <div class="be-empty__icon" style="width:60px;height:60px;font-size:1.5rem">
                            <i class="bi bi-cash-coin"></i>
                        </div>
                        <p class="mb-0">${c.t("admin.dashboard.noMonthRevenue")}</p>
                    </div>
                </#if>
            </section>
        </div>

        <div class="col-xl-6">
            <section class="panel h-100 d-flex flex-column">
                <h2 class="panel__title">${c.t("admin.dashboard.revenue")}</h2>

                <#if stats.revenueByCurrency?has_content>
                    <div class="row g-2">
                        <#list stats.revenueByCurrency?keys as currency>
                            <div class="col-sm-6">
                                <div class="rev-tile">
                                    <span class="rev-tile__cur">${currency}</span>
                                    <b class="rev-tile__val">${stats.revenueByCurrency[currency]?string[",##0.00"]}</b>
                                </div>
                            </div>
                        </#list>
                    </div>
                <#else>
                    <div class="be-empty my-auto py-4">
                        <div class="be-empty__icon" style="width:60px;height:60px;font-size:1.5rem">
                            <i class="bi bi-wallet2"></i>
                        </div>
                        <p class="mb-0">${c.t("admin.dashboard.noRevenue")}</p>
                    </div>
                </#if>
            </section>
        </div>
    </div>

</@a.admin>