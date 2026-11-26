<#import "_page.ftlh" as e>
<#import "../macros/i18n.ftlh" as i>

<@e.page code="403">
    <a href="/login" class="btn btn-outline-light btn-lg">${i.t("error.login")}</a>
</@e.page>
