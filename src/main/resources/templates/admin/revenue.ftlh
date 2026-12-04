<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>

<#assign monthNames = c.t("admin.revenue.months")?split(",")>

<#macro amounts row>
    <#if row.amounts?has_content>
        <#list row.amounts?keys as currency>
            <span class="rev-amount">${row.amounts[currency]?string[",##0.00"]} ${currency}</span>
        </#list>
    <#else>
        0
    </#if>
</#macro>

<@l.main title=c.t("admin.revenue.title")>
    <link rel="stylesheet" href="/css/admin-structure.css">
    <link rel="stylesheet" href="/css/admin-revenue.css">

    <section class="section">
        <div class="wrap">
            <div class="adm-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.revenue.title")}</h1>
                    <p class="muted">${c.t("admin.revenue.subtitle")}</p>
                </div>
            </div>

            <div class="card adm-table-wrap">
                <table class="adm-table rev-table">
                    <thead>
                    <tr>
                        <th>${c.t("admin.revenue.col.month")}</th>
                        <th class="rev-num">${c.t("admin.revenue.col.orders")}</th>
                        <th class="rev-num">${c.t("admin.revenue.col.amount")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#list months as row>
                        <tr<#if row.orders == 0> class="rev-row--empty"</#if>>
                            <td>${monthNames[row.month.monthValue - 1]} ${row.month.year?c}</td>
                            <td class="rev-num">${row.orders?c}</td>
                            <td class="rev-num"><@amounts row=row/></td>
                        </tr>
                    </#list>
                    </tbody>
                    <tfoot>
                    <tr>
                        <td>${c.t("admin.revenue.total")}</td>
                        <td class="rev-num">${total.orders?c}</td>
                        <td class="rev-num"><@amounts row=total/></td>
                    </tr>
                    </tfoot>
                </table>
            </div>

            <!-- Таблица выручки по курсам (137.2) -->
            <div style="margin-top: 40px;">
                <h2 class="h2" style="margin-bottom: 16px;">${c.t("admin.revenue.coursesTitle")}</h2>
            </div>

            <div class="card adm-table-wrap">
                <#if courses?has_content>
                    <table class="adm-table rev-table">
                        <thead>
                        <tr>
                            <th>${c.t("admin.revenue.col.course")}</th>
                            <th class="rev-num">${c.t("admin.revenue.col.orders")}</th>
                            <th class="rev-num">${c.t("admin.revenue.col.amount")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list courses as cRow>
                            <tr>
                                <td style="font-weight: 600;">${cRow.courseTitle}</td>
                                <td class="rev-num">${cRow.orders?c}</td>
                                <td class="rev-num"><@amounts row=cRow/></td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                <#else>
                    <div style="text-align: center; padding: 30px; color: var(--mut);">
                        ${c.t("admin.revenue.coursesEmpty")}
                    </div>
                </#if>
            </div>

            <div style="margin-top: 40px;">
                <h2 class="h2" style="margin-bottom: 16px;">${c.t("admin.revenue.productsTitle")}</h2>
            </div>

            <div class="card adm-table-wrap">
                <#if products?has_content>
                    <table class="adm-table rev-table">
                        <thead>
                        <tr>
                            <th>${c.t("admin.revenue.col.product")}</th>
                            <th>${c.t("admin.revenue.col.type")}</th>
                            <th class="rev-num">${c.t("admin.revenue.col.orders")}</th>
                            <th class="rev-num">${c.t("admin.revenue.col.amount")}</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list products as pRow>
                            <tr>
                                <td style="font-weight: 600;">${pRow.productTitle}</td>
                                <td>${c.t("admin.products.type." + pRow.productType)}</td>
                                <td class="rev-num">${pRow.orders?c}</td>
                                <td class="rev-num"><@amounts row=pRow/></td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                <#else>
                    <div style="text-align: center; padding: 30px; color: var(--mut);">
                        ${c.t("admin.revenue.productsEmpty")}
                    </div>
                </#if>
            </div>
        </div>
    </section>
</@l.main>