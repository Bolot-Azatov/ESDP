<#import "i18n.ftlh" as i>

<#macro panel linked>
    <section class="panel mb-3" id="telegram">
        <h2 class="panel__title"><i class="bi bi-telegram"></i> ${i.t("telegram.panel.title")}</h2>

        <#if telegramUnavailable?? && telegramUnavailable>
            <div class="be-alert be-alert--error mb-3"><i class="bi bi-exclamation-circle"></i><span>${i.t("telegram.panel.unavailable")}</span></div>
        </#if>
        <#if telegramUnlinked?? && telegramUnlinked>
            <div class="be-alert be-alert--success mb-3"><i class="bi bi-check-circle"></i><span>${i.t("telegram.panel.unlinked")}</span></div>
        </#if>

        <#if linked>
            <p class="mb-3"><span class="tag tag--success"><i class="bi bi-check2"></i> ${i.t("telegram.panel.linked")}</span></p>
            <p class="text-secondary mb-3">${i.t("telegram.panel.linkedHint")}</p>
            <form method="post" action="/telegram/unlink">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button type="submit" class="btn btn-outline-secondary">${i.t("telegram.panel.unlink")}</button>
            </form>
        <#else>
            <p class="text-secondary mb-3">${i.t("telegram.panel.hint")}</p>
            <form method="post" action="/telegram/link">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <button type="submit" class="btn btn-primary"><i class="bi bi-telegram"></i> ${i.t("telegram.panel.link")}</button>
            </form>
        </#if>
    </section>
</#macro>
