<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>

<@a.admin title=c.t("admin.corporateClients.title")
pageTitle=c.t("admin.corporateClients.title")
subtitle=c.t("admin.corporateClients.subtitle")
active="corporateClients">

    <#if companies?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack">
                <thead>
                <tr>
                    <th>${c.t("admin.corporateClients.col.company")}</th>
                    <th>${c.t("admin.corporateClients.col.employees")}</th>
                    <th>${c.t("admin.corporateClients.col.avgProgress")}</th>
                    <th></th>
                </tr>
                </thead>
                <tbody>
                <#list companies as company>
                    <tr>
                        <td data-label="${c.t("admin.corporateClients.col.company")}"><b>${company.companyName}</b></td>
                        <td data-label="${c.t("admin.corporateClients.col.employees")}">${company.employees?c}</td>
                        <td data-label="${c.t("admin.corporateClients.col.avgProgress")}">
                            <div class="d-flex align-items-center gap-2">
                                <div class="be-progress flex-grow-1" style="min-width:120px">
                                    <span class="be-progress__fill" style="width:${company.averagePercent?c}%"></span>
                                </div>
                                <span class="small text-nowrap">${company.averagePercent?c}%</span>
                            </div>
                        </td>
                        <td class="text-end">
                            <a class="btn btn-sm btn-outline-primary" href="/admin/corporate-clients/report?company=${company.companyName?url('UTF-8')}">
                                ${c.t("admin.corporateClients.open")}
                            </a>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-people"></i></div>
            <h2 class="h4">${c.t("admin.corporateClients.empty")}</h2>
            <p class="text-secondary">${c.t("admin.corporateClients.emptyHint")}</p>
        </div>
    </#if>
</@a.admin>
