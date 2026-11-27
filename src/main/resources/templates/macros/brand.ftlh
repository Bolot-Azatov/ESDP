<#import "/spring.ftl" as spring>

<#macro logo>
    <span class="be-logo">
        <img class="be-logo__mark" src="/images/brand/logo-mark.svg" width="34" height="34" alt="">
        <span class="be-logo__text"><@spring.message "site.name"/></span>
    </span>
</#macro>
