<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>
<#import "../macros/thread.ftlh" as t>

<@cur.curator title=i.t("curator.dashboard.title") active="dashboard">

    <#if dashboard.admin>
        <div class="be-alert be-alert--info mb-3"><i class="bi bi-shield-lock"></i><span>${i.t("curator.dashboard.adminNote")}</span></div>
    </#if>

    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <a href="/curator/students" class="dash-tile">
                <div class="icon-badge"><i class="bi bi-people"></i></div><i class="bi bi-arrow-up-right dash-tile__go"></i>
                <span class="dash-tile__num" data-count="${dashboard.studentsCount?c}">${dashboard.studentsCount?c}</span>
                <span class="dash-tile__label">${i.t(dashboard.admin?then("curator.dashboard.studentsAll", "curator.dashboard.studentsMine"))}</span>
            </a>
        </div>
        <div class="col-md-4">
            <a href="/curator/submissions" class="dash-tile dash-tile--accent">
                <div class="icon-badge"><i class="bi bi-clipboard-check"></i></div><i class="bi bi-arrow-up-right dash-tile__go"></i>
                <span class="dash-tile__num" data-count="${dashboard.submissionsWaitingCount?c}">${dashboard.submissionsWaitingCount?c}</span>
                <span class="dash-tile__label">${i.t("curator.dashboard.waiting")}</span>
            </a>
        </div>
        <div class="col-md-4">
            <a href="/curator/questions?status=waiting" class="dash-tile">
                <div class="icon-badge"><i class="bi bi-chat-dots"></i></div><i class="bi bi-arrow-up-right dash-tile__go"></i>
                <span class="dash-tile__num" data-count="${dashboard.questionsWaitingCount?c}">${dashboard.questionsWaitingCount?c}</span>
                <span class="dash-tile__label">${i.t("curator.dashboard.questionsWaiting")}</span>
            </a>
        </div>
    </div>

    <#if !dashboard.admin && dashboard.studentsCount == 0>
        <div class="be-alert be-alert--warning mb-3"><i class="bi bi-person-exclamation"></i><span>${i.t("curator.dashboard.noStudents")}</span></div>
    </#if>

    <div class="row g-3">
        <div class="col-xl-7">
            <section class="be-table-wrap queue">
                <div class="queue__head"><b>${i.t("curator.dashboard.queueSubmissions")}</b><a href="/curator/submissions" class="btn btn-sm btn-outline-primary">${i.t("curator.dashboard.allSubmissions")}</a></div>
                <#list dashboard.latestSubmissions as sub>
                    <a href="/curator/submissions/${sub.id?c}">
                        <span class="avatar avatar--sm">${cur.initials(sub.studentName)}</span>
                        <div class="min-w-0"><b class="text-truncate">${sub.itemTitle}</b><small>${sub.studentName} · ${i.t("curator.submissions.module", sub.moduleNumber, sub.moduleTitle)}</small></div>
                        <span class="queue__time">${sub.createdAt.hour?string("00")}:${sub.createdAt.minute?string("00")}<br>${sub.createdAt.dayOfMonth?string("00")}.${sub.createdAt.monthValue?string("00")}</span>
                    </a>
                <#else>
                    <p class="text-secondary p-3 mb-0">${i.t("curator.dashboard.queueSubmissionsEmpty")}</p>
                </#list>
            </section>
        </div>
        <div class="col-xl-5">
            <section class="be-table-wrap queue">
                <div class="queue__head"><b>${i.t("curator.dashboard.queueQuestions")}</b><a href="/curator/questions" class="btn btn-sm btn-outline-primary">${i.t("curator.dashboard.allQuestions")}</a></div>
                <#list dashboard.latestQuestions as th>
                    <a href="/curator/questions/${th.id?c}">
                        <span class="avatar avatar--sm">${t.initials(th.student)}</span>
                        <div class="min-w-0"><b class="text-truncate">${th.subject}</b><small>${th.student.firstName} ${th.student.lastName}</small></div>
                        <span class="queue__time">${th.updatedAt.hour?string("00")}:${th.updatedAt.minute?string("00")}<br>${th.updatedAt.dayOfMonth?string("00")}.${th.updatedAt.monthValue?string("00")}</span>
                    </a>
                <#else>
                    <p class="text-secondary p-3 mb-0">${i.t("curator.dashboard.queueQuestionsEmpty")}</p>
                </#list>
            </section>
        </div>
    </div>

</@cur.curator>
