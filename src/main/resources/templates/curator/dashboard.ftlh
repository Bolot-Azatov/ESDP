<#import "../layout.ftlh" as l>

<@l.main title="Кабинет куратора">
    <link rel="stylesheet" href="/css/curator-dashboard.css">

    <section class="section">
        <div class="wrap">
            <span class="eyebrow">Кабинет куратора</span>
            <h1 class="h2">Обзор</h1>

            <#if dashboard.admin>
                <p class="curator-dash__note">Вы вошли как администратор, поэтому видите всех учеников и все задания.</p>
            </#if>

            <div class="curator-dash">
                <a href="/curator/students" class="card curator-dash__tile">
                    <span class="curator-dash__number">${dashboard.studentsCount}</span>
                    <span class="curator-dash__label">
                        <#if dashboard.admin>учеников на платформе<#else>учеников у меня</#if>
                    </span>
                </a>

                <a href="/curator/submissions" class="card curator-dash__tile">
                    <span class="curator-dash__number">${dashboard.submissionsWaitingCount}</span>
                    <span class="curator-dash__label">заданий ждут проверки</span>
                </a>
            </div>

            <#if !dashboard.admin && dashboard.studentsCount == 0>
                <p class="curator-dash__note">Вам пока не назначили учеников. Их назначает администратор в разделе «Доступы».</p>
            </#if>
        </div>
    </section>
</@l.main>