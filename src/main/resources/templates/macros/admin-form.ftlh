<#import "/spring.ftl" as spring/>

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
               title="Перевод: ${lang.label}">${lang.code?upper_case} · ${status.label}</a>
        </#list>
    </div>
</#macro>
