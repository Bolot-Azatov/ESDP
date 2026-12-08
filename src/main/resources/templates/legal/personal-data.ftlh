<#import "_doc.ftlh" as d>
<#import "../macros/i18n.ftlh" as i>

<@d.doc active="personal-data" title=(page.title)!i.t("footer.personalData")>
    <#if page?? && page.html?has_content>
        <div class="content" data-zoomable>${page.html?no_esc}</div>
    </#if>
</@d.doc>
