<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>

<#assign monthNames = c.t("admin.revenue.months")?split(",")>
<#assign crumbs = [
    {"label": c.t("admin.menu.dashboard"), "url": "/admin"},
    {"label": c.t("admin.menu.revenue"), "url": ""}
]>

<#macro amounts row>
    <#if row.amounts?has_content>
        <#list row.amounts?keys as currency>
            <span class="d-block">${row.amounts[currency]?string[",##0.00"]} ${currency}</span>
        </#list>
    <#else>
        0
    </#if>
</#macro>

<@a.admin title=c.t("admin.revenue.title")
active="revenue"
subtitle=c.t("admin.revenue.subtitle")
crumbs=crumbs>

    <section class="mb-4">
        <div class="be-table-wrap">
            <table class="be-table adm-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("admin.revenue.col.month")}</th>
                    <th>${c.t("admin.revenue.col.orders")}</th>
                    <th>${c.t("admin.revenue.col.amount")}</th>
                </tr>
                </thead>
                <tbody>
                <#list months as row>
                    <tr<#if row.orders == 0> class="text-secondary"</#if>>
                        <td data-label="${c.t("admin.revenue.col.month")}">
                            ${monthNames[row.month.monthValue - 1]} ${row.month.year?c}
                        </td>
                        <td data-label="${c.t("admin.revenue.col.orders")}">${row.orders?c}</td>
                        <td data-label="${c.t("admin.revenue.col.amount")}"><@amounts row=row/></td>
                    </tr>
                </#list>
                </tbody>
                <tfoot>
                <tr class="fw-bold">
                    <td data-label="${c.t("admin.revenue.col.month")}">${c.t("admin.revenue.total")}</td>
                    <td data-label="${c.t("admin.revenue.col.orders")}">${total.orders?c}</td>
                    <td data-label="${c.t("admin.revenue.col.amount")}"><@amounts row=total/></td>
                </tr>
                </tfoot>
            </table>
        </div>
    </section>

    <section class="mb-4">
        <h2 class="h4 fw-bold mb-3">${c.t("admin.revenue.coursesTitle")}</h2>
        <#if courses?has_content>
            <div class="be-table-wrap">
                <table class="be-table adm-table be-table--stack be-table--stack-xl">
                    <thead>
                    <tr>
                        <th>${c.t("admin.revenue.col.course")}</th>
                        <th>${c.t("admin.revenue.col.orders")}</th>
                        <th>${c.t("admin.revenue.col.amount")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#list courses as cRow>
                        <tr>
                            <td data-label="${c.t("admin.revenue.col.course")}" class="text-break fw-semibold">${cRow.courseTitle}</td>
                            <td data-label="${c.t("admin.revenue.col.orders")}">${cRow.orders?c}</td>
                            <td data-label="${c.t("admin.revenue.col.amount")}"><@amounts row=cRow/></td>
                        </tr>
                    </#list>
                    </tbody>
                </table>
            </div>
        <#else>
            <div class="be-empty">
                <div class="be-empty__icon"><i class="bi bi-journal-bookmark"></i></div>
                <h3 class="h5">${c.t("admin.revenue.coursesEmpty")}</h3>
            </div>
        </#if>
    </section>

    <section>
        <h2 class="h4 fw-bold mb-3">${c.t("admin.revenue.productsTitle")}</h2>
        <#if products?has_content>
            <div class="be-table-wrap">
                <table class="be-table adm-table be-table--stack be-table--stack-xl">
                    <thead>
                    <tr>
                        <th>${c.t("admin.revenue.col.product")}</th>
                        <th>${c.t("admin.revenue.col.type")}</th>
                        <th>${c.t("admin.revenue.col.orders")}</th>
                        <th>${c.t("admin.revenue.col.amount")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#list products as pRow>
                        <tr>
                            <td data-label="${c.t("admin.revenue.col.product")}" class="text-break fw-semibold">${pRow.productTitle}</td>
                            <td data-label="${c.t("admin.revenue.col.type")}">
                                ${c.t("admin.products.type." + pRow.productType)}
                            </td>
                            <td data-label="${c.t("admin.revenue.col.orders")}">${pRow.orders?c}</td>
                            <td data-label="${c.t("admin.revenue.col.amount")}"><@amounts row=pRow/></td>
                        </tr>
                    </#list>
                    </tbody>
                </table>
            </div>
        <#else>
            <div class="be-empty">
                <div class="be-empty__icon"><i class="bi bi-box-seam"></i></div>
                <h3 class="h5">${c.t("admin.revenue.productsEmpty")}</h3>
            </div>
        </#if>
    </section>

</@a.admin>
