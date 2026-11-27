<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>

<#assign docs = [
    {"key":"offer", "url":"/legal/offer", "icon":"bi-file-earmark-text", "title":"footer.publicOffer"},
    {"key":"privacy", "url":"/legal/privacy", "icon":"bi-shield-lock", "title":"footer.privacy"},
    {"key":"personal-data", "url":"/legal/personal-data", "icon":"bi-person-check", "title":"footer.personalData"}
]>

<#macro doc active title>
    <@l.main title=title redesign=true pages=true>

        <header class="page-head">
            <div class="container">
                <nav aria-label="breadcrumb">
                    <ol class="breadcrumb mb-0">
                        <li class="breadcrumb-item"><a href="/">${i.t("nav.home")}</a></li>
                        <li class="breadcrumb-item">${i.t("footer.documents")}</li>
                        <li class="breadcrumb-item active" aria-current="page">${title}</li>
                    </ol>
                </nav>
                <h1>${title}</h1>
            </div>
        </header>

        <section class="section section--gray pt-5">
            <div class="container">
                <div class="doc-layout">
                    <nav class="doc-nav" aria-label="${i.t("footer.documents")}">
                        <#list docs as d>
                            <a href="${d.url}"<#if d.key == active> class="active" aria-current="page"</#if>>
                                <i class="bi ${d.icon}"></i> ${i.t(d.title)}
                            </a>
                        </#list>
                    </nav>
                    <article class="doc-body">
                        <div class="doc-meta">
                            <button type="button" class="link-btn" onclick="window.print()">
                                <i class="bi bi-printer me-1"></i>${i.t("legal.print")}
                            </button>
                        </div>
                        <#nested>
                    </article>
                </div>
            </div>
        </section>

    </@l.main>
</#macro>
