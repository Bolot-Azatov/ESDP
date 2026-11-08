<h2 class="student-card__title">${i.t("curator.card.diagnostics")}</h2>
<#if card.diagnosticSubmissions?has_content>
    <div class="card students-table-wrap">
        <table class="admin-table">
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
                    <td>${d.moduleTitle}</td>
                    <td>${d.itemTitle}</td>
                    <td>${f.dateTime(d.createdAt)}</td>
                    <td>${i.t("curator.card.diagnosticScoreValue", d.totalScore, d.maxScore)}</td>
                    <td><span class="diagnostic-level diagnostic-level--${d.level?lower_case}">${i.t("diagnostic.level." + d.level)}</span></td>
                </tr>
            </#list>
            </tbody>
        </table>
    </div>
<#else>
    <div class="card">${i.t("curator.card.noDiagnostics")}</div>
</#if>
