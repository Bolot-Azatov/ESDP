<#function t code args...>
    <#if args?has_content>
        <#return springMacroRequestContext.getMessage(code, args)>
    </#if>
    <#return springMacroRequestContext.getMessage(code)>
</#function>

<#function textOr code default>
    <#return springMacroRequestContext.getMessage(code, default)>
</#function>
