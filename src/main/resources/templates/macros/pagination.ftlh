<#import "i18n.ftlh" as i>

<#macro pager page url extra="">
    <#if page.totalPages gt 1>
        <link rel="stylesheet" href="/css/pagination.css">
        <#local current = page.number>
        <#local last = page.totalPages - 1>
        <nav aria-label="${i.t("pagination.label")}">
            <ul class="be-pagination">
                <#if current gt 0>
                    <li><a href="${url}?${extra}page=${(current - 1)?c}" aria-label="${i.t("pagination.prev")}">‹</a></li>
                <#else>
                    <li class="is-disabled"><span aria-hidden="true">‹</span></li>
                </#if>

                <#list 0..last as n>
                    <#if n == current>
                        <li class="is-active"><span aria-current="page">${(n + 1)?c}</span></li>
                    <#elseif n == 0 || n == last || (n gte current - 2 && n lte current + 2)>
                        <li><a href="${url}?${extra}page=${n?c}">${(n + 1)?c}</a></li>
                    <#elseif n == current - 3 || n == current + 3>
                        <li class="is-gap"><span>…</span></li>
                    </#if>
                </#list>

                <#if current lt last>
                    <li><a href="${url}?${extra}page=${(current + 1)?c}" aria-label="${i.t("pagination.next")}">›</a></li>
                <#else>
                    <li class="is-disabled"><span aria-hidden="true">›</span></li>
                </#if>
            </ul>
        </nav>
    </#if>
</#macro>

<#macro bePager page url extra="">
    <@pager page=page url=url extra=extra/>
</#macro>
