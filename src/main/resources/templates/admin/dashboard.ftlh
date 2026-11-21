<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>

<@l.main title=c.t("admin.dashboard.pageTitle")>

    <section class="section">
        <div class="wrap">

            <span class="eyebrow">
                ${c.t("admin.eyebrow")}
            </span>

            <h1 class="h2">
                ${c.t("admin.dashboard.title")}
            </h1>

            <div class="grid"
                 style="grid-template-columns:
                        repeat(auto-fit, minmax(min(100%, 220px), 1fr));
                        margin-top: 24px;">

                <div class="card">
                    <p class="muted">
                        ${c.t("admin.dashboard.totalUsers")}
                    </p>
                    <h2>${stats.totalUsers?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">
                        ${c.t("admin.dashboard.students")}
                    </p>
                    <h2>${stats.totalStudents?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">
                        ${c.t("admin.dashboard.pendingOrders")}
                    </p>
                    <h2>${stats.pendingOrders?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">
                        ${c.t("admin.dashboard.paidOrders")}
                    </p>
                    <h2>${stats.paidOrders?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">
                        ${c.t("admin.dashboard.activeEnrollments")}
                    </p>
                    <h2>${stats.activeEnrollments?c}</h2>
                </div>

                <div class="card">
                    <p class="muted">
                        ${c.t("admin.dashboard.feedbackWeek")}
                    </p>
                    <h2>${stats.feedbackLast7Days?c}</h2>
                </div>

            </div>

            <div class="card" style="margin-top: 24px;">

                <h2>
                    ${c.t("admin.dashboard.monthRevenue")}
                </h2>

                <#if monthComparison.currentAmounts?has_content
                || monthComparison.previousAmounts?has_content>

                    <div class="grid"
                         style="grid-template-columns:
                                repeat(auto-fit, minmax(180px, 1fr));
                                margin-top: 16px;">

                        <#list monthComparison.currentAmounts?keys as currency>

                            <div class="tile">
                                <span>${currency}</span>

                                <h2>
                                    ${monthComparison.currentAmounts[currency]?string[",##0.00"]}
                                </h2>

                                <#if monthComparison.changesPercent[currency]??>

                                    <#assign change =
                                    monthComparison.changesPercent[currency]>

                                    <#if change gt 0>
                                        <p style="color: #16803c;">
                                            &#8593; +${change?string["0.0"]}%
                                        </p>
                                    <#elseif change lt 0>
                                        <p style="color: #c0392b;">
                                            &#8595; ${change?string["0.0"]}%
                                        </p>
                                    <#else>
                                        <p class="muted">
                                            ${c.t("admin.dashboard.noChange")}
                                        </p>
                                    </#if>

                                </#if>
                            </div>

                        </#list>


                        <#list monthComparison.previousAmounts?keys as currency>
                            <#if !monthComparison.currentAmounts[currency]??>
                                <div class="tile">
                                    <span>${currency}</span>
                                    <h2>0.00</h2>
                                    <p style="color: #c0392b;">
                                        &#8595; -100.0%
                                    </p>
                                </div>
                            </#if>
                        </#list>

                    </div>

                <#else>
                    <p class="muted">
                        ${c.t("admin.dashboard.noMonthRevenue")}
                    </p>
                </#if>

                <p style="margin-top: 20px;">
                    <a href="/admin/stats/revenue">
                        ${c.t("admin.dashboard.revenueDetails")}
                    </a>
                </p>

            </div>

            <div class="card" style="margin-top: 24px;">

                <h2>
                    ${c.t("admin.dashboard.revenue")}
                </h2>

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
                        ${c.t("admin.dashboard.noRevenue")}
                    </p>
                </#if>

            </div>

        </div>
    </section>

</@l.main>
