<#-- Самодиагностика в карточке ученика (подключается из student-card.ftlh) -->
<h2 class="h5 mb-3">${i.t("curator.card.diagnostics")}</h2>
<#if card.diagnosticSubmissions?has_content>
    <div class="be-table-wrap">
        <table class="be-table be-table--stack be-table--stack-xl">
            <thead>
            <tr>
                <th>${i.t("curator.card.diagnosticModule")}</th>
                <th>${i.t("curator.card.diagnosticTest")}</th>
                <th>${i.t("curator.card.date")}</th>
                <th>${i.t("curator.card.diagnosticScore")}</th>
                <th>${i.t("curator.card.diagnosticLevel")}</th>
            </tr>
            </thead>
            <tbody>
            <#list card.diagnosticSubmissions as d>
                <tr>
                    <td data-label="${i.t("curator.card.diagnosticModule")}">${d.moduleTitle}</td>
                    <td data-label="${i.t("curator.card.diagnosticTest")}" class="fw-bold">${d.itemTitle}</td>
                    <td data-label="${i.t("curator.card.date")}" class="text-nowrap">${f.dateTime(d.createdAt)}</td>
                    <td data-label="${i.t("curator.card.diagnosticScore")}">${i.t("curator.card.diagnosticScoreValue", d.totalScore, d.maxScore)}</td>
                    <td data-label="${i.t("curator.card.diagnosticLevel")}"><@cur.levelTag d.level/></td>
                </tr>
            </#list>
            </tbody>
        </table>
    </div>
<#else>
    <div class="panel text-secondary">${i.t("curator.card.noDiagnostics")}</div>
</#if>
