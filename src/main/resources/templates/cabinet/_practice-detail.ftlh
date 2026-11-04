<#-- Фрагмент рецензии для «Мои практики» (128.4): без шапки и меню, вставляется в таблицу скриптом -->
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<div class="pr-detail__block">
    <div class="pr-detail__label">${c.t("cabinet.practices.myAnswer")} · ${f.dateTime(practice.submittedAt)}</div>
    <p class="pr-detail__text">${practice.studentAnswer}</p>
</div>

<div class="pr-detail__block">
    <div class="pr-detail__label">
        ${c.t("lesson.practice.comment")}
        <#if practice.curatorName??> ${practice.curatorName}</#if>
        <#if practice.reviewedAt??> · ${f.dateTime(practice.reviewedAt)}</#if>
    </div>
    <p class="pr-detail__text"><#if practice.curatorFeedback?has_content>${practice.curatorFeedback}<#else>${c.t("cabinet.practices.noFeedback")}</#if></p>
</div>
