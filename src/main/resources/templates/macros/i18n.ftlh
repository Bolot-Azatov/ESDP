<#-- Текст из messages/*.properties на языке пользователя:
     ${i.t("curator.menu.title")}, с параметрами — ${i.t("curator.card.module", 1, "Сон")} -->
<#function t code args...>
    <#if args?has_content>
        <#return springMacroRequestContext.getMessage(code, args)>
    </#if>
    <#return springMacroRequestContext.getMessage(code)>
</#function>
