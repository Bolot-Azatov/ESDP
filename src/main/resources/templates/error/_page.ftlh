<#import "../layout.ftlh" as l>
<#import "../macros/i18n.ftlh" as i>

<#macro page code>
    <#assign title = i.t("error." + code + ".title")>
    <@l.main title=title redesign=true pages=true>

        <div class="error-page">
            <canvas id="errorCanvas" aria-hidden="true"></canvas>
            <div class="error-page__inner">
                <span class="eyebrow justify-content-center" style="color:#A9C6FF">${i.t("error.label", code)}</span>
                <div class="error-code" aria-hidden="true">
                    <#list 0..code?length - 1 as n><span>${code[n]}</span></#list>
                </div>
                <h1>${title}</h1>
                <p>${i.t("error." + code + ".text")}</p>
                <div class="d-flex flex-wrap justify-content-center gap-2 mt-4">
                    <a href="/" class="btn btn-light btn-lg text-primary"><i class="bi bi-house me-1"></i> ${i.t("error.home")}</a>
                    <#nested>
                </div>
                <div class="error-links">
                    <a href="/courses">${i.t("nav.courses")}</a>
                    <a href="/about">${i.t("nav.about")}</a>
                    <a href="/contacts">${i.t("nav.contacts")}</a>
                </div>
            </div>
        </div>

    </@l.main>
</#macro>
