<#import "/spring.ftl" as spring/>

<#-- Ошибки валидации поля формы: <@af.errors "moduleForm.title"/> -->
<#macro errors path>
    <@spring.bind path/>
    <#list spring.status.errorMessages as error>
        <span class="field-error">${error}</span>
    </#list>
</#macro>
