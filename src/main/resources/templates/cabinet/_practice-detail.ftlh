<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<div class="pr-detail__inner">
    <div class="pr-detail__box">
        <small>${c.t("cabinet.practices.myAnswer")} · ${f.dateTime(practice.submittedAt)}</small>
        ${practice.studentAnswer}
    </div>
    <div class="pr-detail__box">
        <small>
            ${c.t("lesson.practice.comment")}<#if practice.curatorName??> ${practice.curatorName}</#if><#if practice.reviewedAt??> · ${f.dateTime(practice.reviewedAt)}</#if>
        </small>
        <#if practice.curatorFeedback?has_content>
            ${practice.curatorFeedback}
        <#else>
            <span class="text-secondary">${c.t("cabinet.practices.noFeedback")}</span>
        </#if>
    </div>
</div>