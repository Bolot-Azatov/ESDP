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
    <script src="https://cdn.jsdelivr.net/npm/tinymce@7.9.1/tinymce.min.js" referrerpolicy="origin" integrity="sha384-iy+2/hS0JAwbPvXz6SU2zPXPItmY660ajxpp4mhbgX8RZEyUBFvzwXbOqw0J/cDp" crossorigin="anonymous"></script>
    <script src="/js/redesign/rich-editor.js" defer></script>
</#macro>