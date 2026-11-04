<#import "/spring.ftl" as spring/>
<#import "cabinet.ftlh" as c>

<#-- Ошибки валидации поля формы: <@af.errors "moduleForm.title"/> -->
<#macro errors path>
    <@spring.bind path/>
    <#list spring.status.errorMessages as error>
        <span class="field-error">${error}</span>
    </#list>
</#macro>

<#macro translationLinks statuses baseUrl>
    <div class="adm-langs">
        <#list languages as lang>
            <#assign status = statuses[lang.code]>
            <a href="${baseUrl}${lang.code}" class="adm-lang adm-lang--${status.name()?lower_case}"
               title="${c.t("admin.translation.linkTitle", lang.label)}">${lang.code?upper_case} · ${c.t("admin.translation.status." + status.name())}</a>
        </#list>
    </div>
</#macro>

<#macro versionTabs current editUrl translationsUrl statuses kind>
    <div class="adm-versions">
        <div class="adm-lang-tabs">
            <a href="${editUrl}"
               class="btn adm-btn <#if current == "ru">btn--primary<#else>btn-secondary</#if>">RU · ${c.t("admin.version.base")}</a>
            <#list languages as lang>
                <#assign status = statuses[lang.code].name()>
                <a href="${translationsUrl}${lang.code}" title="${c.t("admin.translation.linkTitle", lang.label)}"
                   class="btn adm-btn <#if current == lang.code>btn--primary<#else>btn-secondary</#if>">${lang.code?upper_case}
                    <span class="adm-lang adm-lang--${status?lower_case}">${c.t("admin.translation.status." + status)}</span></a>
            </#list>
        </div>
        <ul class="adm-legend">
            <#list ["READY", "PARTIAL", "NONE"] as status>
                <li>
                    <span class="adm-lang adm-lang--${status?lower_case}">${c.t("admin.translation.status." + status)}</span>
                    ${c.t("admin.version.legend." + kind + "." + status)}
                </li>
            </#list>
        </ul>
    </div>
    <#if versionMessage??>
        <div class="alert alert--success adm-alert">${versionMessage}</div>
    </#if>
    <script src="/js/unsaved-guard.js" defer></script>
</#macro>

<#macro baseNote isNew=false>
    <div class="card adm-note">
        ${c.t("admin.base.note")}
        <#if isNew>${c.t("admin.base.afterSave")}</#if>
    </div>
</#macro>

<#macro formatToolbar>
    <script src="/js/format-toolbar.js"
            data-bold="${c.t("admin.fmt.bold")}" data-bold-title="${c.t("admin.fmt.boldTitle")}" data-bold-sample="${c.t("admin.fmt.boldSample")}"
            data-italic="${c.t("admin.fmt.italic")}" data-italic-title="${c.t("admin.fmt.italicTitle")}" data-italic-sample="${c.t("admin.fmt.italicSample")}"
            data-heading="${c.t("admin.fmt.heading")}" data-heading-sample="${c.t("admin.fmt.headingSample")}"
            data-list="${c.t("admin.fmt.list")}" data-list-sample="${c.t("admin.fmt.listSample")}"
            data-link="${c.t("admin.fmt.link")}" data-link-prompt="${c.t("admin.fmt.linkPrompt")}" data-link-sample="${c.t("admin.fmt.linkSample")}"
            data-preview="${c.t("admin.fmt.preview")}" data-preview-title="${c.t("admin.fmt.previewTitle")}"
            data-preview-empty="${c.t("admin.fmt.previewEmpty")}" data-preview-error="${c.t("admin.fmt.previewError")}"></script>
</#macro>
