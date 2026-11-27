<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/format.ftlh" as f>

<@cur.curator title=card.studentName active="students" back="/curator/students" backLabel=i.t("curator.card.back")>

    <section class="panel mb-4">
        <div class="student-head">
            <span class="avatar avatar--lg">${cur.initials(card.studentName)}</span>
            <div class="min-w-0">
                <span class="eyebrow mb-1">${i.t("curator.card.title")}</span>
                <h2 class="h3 mb-0">${card.studentName}</h2>
                <div class="student-head__contacts">
                    <a href="mailto:${card.studentEmail}"><i class="bi bi-envelope me-1"></i>${card.studentEmail}</a>
                    <span><i class="bi bi-telephone me-1"></i><#if card.studentPhone?has_content>${card.studentPhone}<#else>${i.t("curator.card.noPhone")}</#if></span>
                </div>
            </div>
            <div class="ring-progress" style="--p:${card.percent?c}" role="img" aria-label="${i.t("curator.card.progress", card.percent)}"><b>${card.percent?c}%</b></div>
        </div>
        <div class="d-flex flex-wrap gap-2 mt-3">
            <span class="tag tag--blue"><i class="bi bi-journal-bookmark"></i> ${card.courseTitle}</span>
            <#if card.accessEndDate??>
                <span class="tag"><i class="bi bi-calendar-check"></i> ${i.t("curator.card.accessEnd", f.date(card.accessEndDate))}</span>
            </#if>
            <@cur.accessTag card.status/>
        </div>
    </section>

    <div class="row g-4">
        <div class="col-12">
            <h2 class="h5 mb-3">${i.t("curator.card.program")}</h2>
            <#if card.modules?has_content>
                <div class="accordion program-acc mod-list">
                    <#assign opened = false>
                    <#list card.modules as m>
                        <#assign doneCount = 0>
                        <#assign mandatoryLeft = 0>
                        <#list m.items as item>
                            <#if card.completedItemIds?seq_contains(item.id)>
                                <#assign doneCount = doneCount + 1>
                            <#elseif item.isMandatory!true>
                                <#assign mandatoryLeft = mandatoryLeft + 1>
                            </#if>
                        </#list>
                        <#-- Модуль пройден, когда выполнены все обязательные элементы -->
                        <#assign moduleDone = m.items?has_content && mandatoryLeft == 0>
                        <#-- Раскрыт первый незавершённый модуль -->
                        <#assign expand = !moduleDone && !opened>
                        <#if expand><#assign opened = true></#if>
                        <div class="accordion-item">
                            <h3 class="accordion-header">
                                <button class="accordion-button<#if !expand> collapsed</#if>" type="button" data-bs-toggle="collapse" data-bs-target="#mod${m?counter}" aria-expanded="${expand?c}" aria-controls="mod${m?counter}">
                                    <#if moduleDone>
                                        <span class="mod-num is-done"><i class="bi bi-check-lg"></i></span>
                                    <#else>
                                        <span class="mod-num">${m.number?string("00")}</span>
                                    </#if>
                                    <span>${i.t("curator.card.module", m.number, m.module.title)}</span>
                                    <span class="mod-count">${i.t("curator.card.moduleCount", doneCount, m.items?size)}</span>
                                </button>
                            </h3>
                            <div id="mod${m?counter}" class="accordion-collapse collapse<#if expand> show</#if>">
                                <div class="accordion-body">
                                    <#if m.items?has_content>
                                        <ul class="item-list">
                                            <#list m.items as item>
                                                <#if card.completedItemIds?seq_contains(item.id)>
                                                    <li class="is-done"><i class="bi bi-check-circle-fill"></i> ${item.title}<#if !(item.isMandatory!true)> <small class="text-secondary">${i.t("curator.card.optional")}</small></#if></li>
                                                <#else>
                                                    <li class="is-todo"><i class="bi bi-circle"></i> ${item.title}<#if !(item.isMandatory!true)> <small class="text-secondary">${i.t("curator.card.optional")}</small></#if></li>
                                                </#if>
                                            </#list>
                                        </ul>
                                    <#else>
                                        <p class="text-secondary mb-0">${i.t("curator.card.emptyModule")}</p>
                                    </#if>
                                </div>
                            </div>
                        </div>
                    </#list>
                </div>
            <#else>
                <div class="panel text-secondary">${i.t("curator.card.emptyProgram")}</div>
            </#if>
        </div>

        <div class="col-12">
            <h2 class="h5 mb-3">${i.t("curator.card.practices")}</h2>
            <#if card.submissions?has_content>
                <div class="be-table-wrap mb-4">
                    <table class="be-table be-table--stack be-table--stack-xl">
                        <thead>
                        <tr>
                            <th>${i.t("curator.card.task")}</th>
                            <th>${i.t("curator.card.date")}</th>
                            <th>${i.t("curator.card.status")}</th>
                            <th><span class="visually-hidden">${i.t("curator.card.action")}</span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list card.submissions as s>
                            <tr>
                                <td data-label="${i.t("curator.card.task")}" class="fw-bold">${s.itemTitle}</td>
                                <td data-label="${i.t("curator.card.date")}" class="text-nowrap">${f.dateTime(s.createdAt)}</td>
                                <td data-label="${i.t("curator.card.status")}"><@cur.reviewTag s.status/></td>
                                <td data-label="" class="text-end">
                                    <#if s.status == "SUBMITTED">
                                        <a href="/curator/submissions/${s.id?c}" class="btn btn-sm btn-primary">${i.t("curator.submissions.check")}</a>
                                    <#else>
                                        <a href="/curator/submissions/${s.id?c}" class="btn btn-sm btn-outline-primary">${i.t("curator.card.open")}</a>
                                    </#if>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="panel text-secondary mb-4">${i.t("curator.card.noPractices")}</div>
            </#if>

            <#include "_diagnostics.ftlh">
        </div>
    </div>

</@cur.curator>
