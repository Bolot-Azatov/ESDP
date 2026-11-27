<#import "/spring.ftl" as spring>

<#macro logo>
    <span class="be-logo">
        <img class="be-logo__mark be-logo__mark--dark" src="/images/brand/logo-mark.svg" width="34" height="34" alt="">
        <img class="be-logo__mark be-logo__mark--light" src="/images/brand/logo-mark-light.svg" width="34" height="34" alt="">
        <span class="be-logo__text"><@spring.message "site.name"/></span>
    </span>
</#macro>
