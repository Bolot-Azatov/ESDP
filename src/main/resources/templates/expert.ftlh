<#import "layout.ftlh" as l>
<#import "macros/i18n.ftlh" as i>

<#macro text key>
    <#assign value = i.t(key)>
    <#if value?contains("[")>
        <span class="placeholder-text">${value}</span>
    <#else>
        ${value}
    </#if>
</#macro>

<#assign bio = [
{"key":"education", "icon":"bi-mortarboard"},
{"key":"experience", "icon":"bi-briefcase"},
{"key":"achievements", "icon":"bi-award"}
]>

<#assign approach = [
{"key":"science", "icon":"bi-search-heart"},
{"key":"personal", "icon":"bi-person-heart"},
{"key":"practice", "icon":"bi-calendar-check"}
]>

<@l.main title=i.t("expert.page.title") redesign=true pages=true>

    <header class="page-head expert-hero">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-center">
                <div class="col-lg-7">
                    <nav aria-label="breadcrumb">
                        <ol class="breadcrumb mb-0">
                            <li class="breadcrumb-item"><a href="/">${i.t("nav.home")}</a></li>
                            <li class="breadcrumb-item active" aria-current="page">${i.t("expert.page.eyebrow")}</li>
                        </ol>
                    </nav>
                    <span class="eyebrow mt-3" style="color:#A9C6FF">${i.t("expert.profile.title")}</span>
                    <h1><#if page??>${page.title}<#else><@text key="expert.profile.name"/></#if></h1>
                    <p class="page-head__lead"><@text key="expert.profile.founder"/></p>
                    <#if page?? && page.html?has_content>
                        <div class="page-head__lead" data-zoomable>${page.html?no_esc}</div>
                    <#else>
                        <p class="page-head__lead"><@text key="expert.profile.description"/></p>
                    </#if>
                </div>
                <div class="col-lg-5" data-reveal="zoom">
                    <div class="expert-photo">
                        <div class="expert-photo__ring"></div>
                        <div class="expert-photo__ring"></div>
                        <i class="bi bi-person" aria-hidden="true"></i>
                        <div class="expert-photo__caption">
                            <b class="d-block"><#if page??>${page.title}<#else><@text key="expert.profile.name"/></#if></b>
                            <small>${i.t("expert.photo.alt")}</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </header>

    <section class="section" id="biography">
        <div class="container">
            <div class="row g-4 g-lg-5">
                <div class="col-lg-4 expert-bio__heading" data-reveal="left">
                    <span class="eyebrow">${i.t("expert.bio.eyebrow")}</span>
                    <h2 class="section-title">${i.t("expert.bio.title")}</h2>
                </div>
                <div class="col-lg-8">
                    <ol class="bio">
                        <#list bio as item>
                            <li data-reveal style="--d:${(item?index * 0.08)?c}s">
                                <div class="icon-badge"><i class="bi ${item.icon}"></i></div>
                                <div>
                                    <h3>${i.t("expert.bio." + item.key + ".title")}</h3>
                                    <p class="mb-0"><@text key="expert.bio." + item.key/></p>
                                </div>
                            </li>
                        </#list>
                    </ol>
                </div>
            </div>
        </div>
    </section>

    <section class="section section--gray" id="approach">
        <div class="container">
            <div class="text-center mb-5" data-reveal>
                <span class="eyebrow">${i.t("expert.approach.eyebrow")}</span>
                <h2 class="section-title">${i.t("expert.approach.title")}</h2>
            </div>
            <div class="row g-4">
                <#list approach as item>
                    <div class="col-md-4" data-reveal style="--d:${(item?index * 0.08)?c}s">
                        <div class="feature-card">
                            <div class="icon-badge"><i class="bi ${item.icon}"></i></div>
                            <h3>${i.t("expert.approach." + item.key + ".title")}</h3>
                            <p class="mb-0"><@text key="expert.approach." + item.key + ".description"/></p>
                        </div>
                    </div>
                </#list>
            </div>
            <div class="d-flex flex-wrap justify-content-center gap-2 mt-5" data-reveal>
                <a href="/courses" class="btn btn-primary btn-lg">${i.t("footer.allCourses")} <i class="bi bi-arrow-right ms-1"></i></a>
                <a href="/about" class="btn btn-outline-primary btn-lg">${i.t("nav.about")}</a>
            </div>
        </div>
    </section>

</@l.main>
