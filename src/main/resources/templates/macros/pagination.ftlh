<#macro pager page url extra="">
    <#if page.totalPages gt 1>
        <link rel="stylesheet" href="/css/pagination.css">
        <#local current = page.number>
        <#local last = page.totalPages - 1>
        <nav class="pager" aria-label="Страницы">
            <#if current gt 0>
                <a class="pager__link" href="${url}?${extra}page=${(current - 1)?c}">‹</a>
            <#else>
                <span class="pager__link pager__link--off">‹</span>
            </#if>

            <#list 0..last as i>
                <#if i == current>
                    <span class="pager__link pager__link--active">${(i + 1)?c}</span>
                <#elseif i == 0 || i == last || (i gte current - 2 && i lte current + 2)>
                    <a class="pager__link" href="${url}?${extra}page=${i?c}">${(i + 1)?c}</a>
                <#elseif i == current - 3 || i == current + 3>
                    <span class="pager__dots">…</span>
                </#if>
            </#list>

            <#if current lt last>
                <a class="pager__link" href="${url}?${extra}page=${(current + 1)?c}">›</a>
            <#else>
                <span class="pager__link pager__link--off">›</span>
            </#if>
        </nav>
    </#if>
</#macro>

<#macro bePager page url extra="">
    <#if page.totalPages gt 1>
        <#local current = page.number>
        <#local last = page.totalPages - 1>
        <nav aria-label="Страницы">
            <ul class="be-pagination">
                <#if current gt 0>
                    <li><a href="${url}?${extra}page=${(current - 1)?c}"><i class="bi bi-chevron-left"></i></a></li>
                <#else>
                    <li class="is-disabled"><span><i class="bi bi-chevron-left"></i></span></li>
                </#if>

                <#list 0..last as i>
                    <#if i == current>
                        <li class="is-active"><span aria-current="page">${(i + 1)?c}</span></li>
                    <#elseif i == 0 || i == last || (i gte current - 2 && i lte current + 2)>
                        <li><a href="${url}?${extra}page=${i?c}">${(i + 1)?c}</a></li>
                    <#elseif i == current - 3 || i == current + 3>
                        <li class="is-gap"><span>…</span></li>
                    </#if>
                </#list>

                <#if current lt last>
                    <li><a href="${url}?${extra}page=${(current + 1)?c}"><i class="bi bi-chevron-right"></i></a></li>
                <#else>
                    <li class="is-disabled"><span><i class="bi bi-chevron-right"></i></span></li>
                </#if>
            </ul>
        </nav>
    </#if>
</#macro>