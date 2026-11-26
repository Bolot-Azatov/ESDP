<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>

<@cur.curator title=i.t("curator.dashboard.title") active="dashboard">

    <#if dashboard.admin>
        <div class="be-alert be-alert--info mb-3"><i class="bi bi-shield-lock"></i><span>${i.t("curator.dashboard.adminNote")}</span></div>
    </#if>

    <div class="row g-3 mb-4">
        <div class="col-md-6">
            <a href="/curator/students" class="dash-tile">
                <div class="icon-badge"><i class="bi bi-people"></i></div><i class="bi bi-arrow-up-right dash-tile__go"></i>
                <span class="dash-tile__num" data-count="${dashboard.studentsCount?c}">${dashboard.studentsCount?c}</span>
                <span class="dash-tile__label">${i.t(dashboard.admin?then("curator.dashboard.studentsAll", "curator.dashboard.studentsMine"))}</span>
            </a>
        </div>
        <div class="col-md-6">
            <a href="/curator/submissions" class="dash-tile dash-tile--accent">
                <div class="icon-badge"><i class="bi bi-clipboard-check"></i></div><i class="bi bi-arrow-up-right dash-tile__go"></i>
                <span class="dash-tile__num" data-count="${dashboard.submissionsWaitingCount?c}">${dashboard.submissionsWaitingCount?c}</span>
                <span class="dash-tile__label">${i.t("curator.dashboard.waiting")}</span>
            </a>
        </div>
    </div>

    <#if !dashboard.admin && dashboard.studentsCount == 0>
        <div class="be-alert be-alert--warning"><i class="bi bi-person-exclamation"></i><span>${i.t("curator.dashboard.noStudents")}</span></div>
    </#if>

</@cur.curator>
