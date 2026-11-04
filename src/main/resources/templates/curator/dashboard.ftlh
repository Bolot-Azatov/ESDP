<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>

<@l.main title=i.t("curator.menu.title")>
    <link rel="stylesheet" href="/css/curator-dashboard.css">

    <section class="section">
        <div class="wrap">
            <span class="eyebrow">${i.t("curator.eyebrow")}</span>
            <h1 class="h2">${i.t("curator.dashboard.title")}</h1>

            <#if dashboard.admin>
                <p class="curator-dash__note">${i.t("curator.dashboard.adminNote")}</p>
            </#if>

            <div class="curator-dash">
                <a href="/curator/students" class="card curator-dash__tile">
                    <span class="curator-dash__number">${dashboard.studentsCount}</span>
                    <span class="curator-dash__label">
                        ${i.t(dashboard.admin?then("curator.dashboard.studentsAll", "curator.dashboard.studentsMine"))}
                    </span>
                </a>

                <a href="/curator/submissions" class="card curator-dash__tile">
                    <span class="curator-dash__number">${dashboard.submissionsWaitingCount}</span>
                    <span class="curator-dash__label">${i.t("curator.dashboard.waiting")}</span>
                </a>
            </div>

            <#if !dashboard.admin && dashboard.studentsCount == 0>
                <p class="curator-dash__note">${i.t("curator.dashboard.noStudents")}</p>
            </#if>
        </div>
    </section>
</@l.main>