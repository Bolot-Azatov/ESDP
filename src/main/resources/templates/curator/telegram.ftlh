<#import "../macros/curator.ftlh" as cur>
<#import "../macros/i18n.ftlh" as i>
<#import "../macros/telegram.ftlh" as tg>

<@cur.curator title=i.t("telegram.panel.title") active="telegram">

    <#if telegramEnabled>
        <@tg.panel linked=telegramLinked/>
    <#else>
        <section class="panel mb-3">
            <h2 class="panel__title"><i class="bi bi-telegram"></i> ${i.t("telegram.panel.title")}</h2>
            <p class="text-secondary mb-0">${i.t("telegram.panel.disabled")}</p>
        </section>
    </#if>

</@cur.curator>
