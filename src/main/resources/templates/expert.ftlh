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
                    <p class="page-head__lead"><#if (page.subtitle)?has_content>${page.subtitle}<#else><@text key="expert.profile.founder"/></#if></p>
                    <#if (page.summary)?has_content>
                        <p class="page-head__lead">${page.summary}</p>
                    </#if>
                </div>
                <div class="col-lg-5" data-reveal="zoom">
                    <div class="expert-photo">
                        <#if (page.imageUrl)?has_content>
                            <img src="${page.imageUrl}" alt="<#if page??>${page.title}</#if>">
                        <#else>
                            <div class="expert-photo__ring"></div>
                            <div class="expert-photo__ring"></div>
                            <i class="bi bi-person" aria-hidden="true"></i>
                        </#if>
                        <div class="expert-photo__caption">
                            <b class="d-block"><#if page??>${page.title}<#else><@text key="expert.profile.name"/></#if></b>
                            <small>${i.t("expert.photo.alt")}</small>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </header>

    <#if page?? && page.html?has_content>
        <section class="section" id="biography">
            <div class="container">
                <div class="row justify-content-center">
                    <div class="col-lg-9">
                        <div class="expert-content" data-zoomable>${page.html?no_esc}</div>
                    </div>
                </div>
            </div>
        </section>
    </#if>

    <section class="section section--gray" id="documents">
        <div class="container">
            <div class="text-center mb-5" data-reveal>
                <span class="eyebrow">${i.t("expert.docs.eyebrow")}</span>
                <h2 class="section-title">${i.t("expert.docs.title")}</h2>
                <p class="lead-muted mb-0">${i.t("expert.docs.hint")}</p>
            </div>
            <div class="row g-4 justify-content-center" data-zoomable>
                <div class="col-lg-7" data-reveal>
                    <figure class="doc-card">
                        <img src="/images/expert/diploma-health-coach.jpg" alt="${i.t("expert.docs.diploma.title")}" loading="lazy">
                        <figcaption>
                            <b>${i.t("expert.docs.diploma.title")}</b>
                            <span>${i.t("expert.docs.diploma.meta")}</span>
                        </figcaption>
                    </figure>
                </div>
                <div class="col-lg-5" data-reveal style="--d:.08s">
                    <figure class="doc-card">
                        <img src="/images/expert/certificate-preventive-nutritionist.jpg" alt="${i.t("expert.docs.certificate.title")}" loading="lazy">
                        <figcaption>
                            <b>${i.t("expert.docs.certificate.title")}</b>
                            <span>${i.t("expert.docs.certificate.meta")}</span>
                        </figcaption>
                    </figure>
                </div>
            </div>
            <div class="d-flex flex-wrap justify-content-center gap-2 mt-5" data-reveal>
                <a href="/courses" class="btn btn-primary btn-lg">${i.t("footer.allCourses")} <i class="bi bi-arrow-right ms-1"></i></a>
                <a href="/about" class="btn btn-outline-primary btn-lg">${i.t("nav.about")}</a>
            </div>
        </div>
    </section>

</@l.main>
