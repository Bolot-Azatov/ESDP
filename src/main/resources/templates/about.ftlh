<#import "layout.ftlh" as l>
<#import "macros/i18n.ftlh" as i>

<#assign tools = [
{"num":"1", "icon":"bi-book"},
{"num":"2", "icon":"bi-clipboard2-pulse"},
{"num":"3", "icon":"bi-hand-index-thumb"},
{"num":"4", "icon":"bi-lightning-charge"},
{"num":"5", "icon":"bi-sunrise"},
{"num":"6", "icon":"bi-graph-up-arrow"},
{"num":"7", "icon":"bi-patch-check"},
{"num":"8", "icon":"bi-person-badge"}
]>

<#assign principles = ["1", "2", "3", "4", "5", "6", "7"]>

<#assign pageHeading = (page.title)!i.t("about.page.title")>

<@l.main title=pageHeading redesign=true pages=true>

    <header class="page-head">
        <div class="container">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/">${i.t("nav.home")}</a></li>
                    <li class="breadcrumb-item active" aria-current="page">${pageHeading}</li>
                </ol>
            </nav>
            <h1>${pageHeading}</h1>
            <p class="page-head__lead"><#if (page.subtitle)?has_content>${page.subtitle}<#else>${i.t("about.page.lead")}</#if></p>
        </div>
    </header>

    <section class="section" id="school">
        <div class="container">
            <div class="row g-4 g-lg-5">
                <div class="col-lg-7" data-reveal="left">
                    <#if page?? && page.html?has_content>
                        <div class="expert-content" data-zoomable>${page.html?no_esc}</div>
                    <#else>
                        <p class="expert-content">${i.t("about.mission.description")}</p>
                    </#if>
                </div>
                <div class="col-lg-5" data-reveal="right">
                    <figure class="about-model" data-zoomable>
                        <img src="/images/about/brain-ecology-model.webp" alt="${i.t("about.model.alt")}" width="1049" height="1280" loading="lazy">
                    </figure>
                </div>
            </div>
        </div>
    </section>

    <section class="section section--gray" id="method">
        <div class="container">
            <div class="row g-4 g-lg-5">
                <div class="col-lg-5">
                    <div class="position-sticky" style="top:100px" data-reveal>
                        <span class="eyebrow">${i.t("about.method.eyebrow")}</span>
                        <h2 class="section-title">${i.t("about.method.title")}</h2>
                        <p class="lead-muted"><#if (page.summary)?has_content>${page.summary}<#else>${i.t("about.method.description")}</#if></p>
                        <p>${i.t("about.method.result")}</p>
                        <a href="/courses" class="btn btn-primary mt-2">${i.t("footer.allCourses")} <i class="bi bi-arrow-right ms-1"></i></a>
                    </div>
                </div>
                <div class="col-lg-7">
                    <p class="fw-bold mb-3" data-reveal>${i.t("about.method.tools")}</p>
                    <ol class="v-steps" data-v-steps>
                        <span class="v-steps__fill" aria-hidden="true"></span>
                        <#list tools as tool>
                            <li class="v-step" data-reveal style="--d:${(tool?index * 0.05)?c}s">
                                <span class="v-step__num"><i class="bi ${tool.icon}"></i></span>
                                <div class="v-step__body">
                                    <b>${i.t("about.method.tool" + tool.num + ".title")}</b>
                                    <span>${i.t("about.method.tool" + tool.num + ".description")}</span>
                                </div>
                            </li>
                        </#list>
                    </ol>
                </div>
            </div>
        </div>
    </section>

    <section class="section" id="principles">
        <div class="container">
            <div class="text-center mb-4" data-reveal>
                <span class="eyebrow">${i.t("about.principles.eyebrow")}</span>
                <h2 class="section-title">${i.t("about.principles.title")}</h2>
            </div>
            <ul class="principles" data-reveal>
                <#list principles as num>
                    <li><i class="bi bi-check2-circle"></i> ${i.t("about.principles.p" + num)}</li>
                </#list>
            </ul>
            <div class="principles-note" data-reveal>
                <p>${i.t("about.principles.note")}</p>
                <p class="principles-note__warning"><i class="bi bi-info-circle"></i> ${i.t("about.principles.disclaimer")}</p>
            </div>
        </div>
    </section>

    <section class="section section--gray" id="mission">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-center">
                <div class="col-lg-5" data-reveal="left">
                    <span class="eyebrow">${i.t("about.mission.eyebrow")}</span>
                    <h2 class="section-title">${i.t("about.mission.title")}</h2>
                    <a href="/expert" class="btn btn-outline-primary mt-2">${i.t("footer.aboutExpert")} <i class="bi bi-arrow-right ms-1"></i></a>
                </div>
                <div class="col-lg-7" data-reveal="right">
                    <div class="about-quote">
                        <p>${i.t("about.mission.description")}</p>
                        <p class="about-quote__closing">${i.t("about.mission.closing")}</p>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="py-5">
        <div class="container">
            <div class="cta-strip d-flex flex-column flex-md-row align-items-md-center gap-3 gap-md-4" data-reveal="zoom">
                <div class="flex-grow-1">
                    <h2 class="h3 mb-1">${i.t("about.cta.title")}</h2>
                </div>
                <a class="btn btn-light text-primary flex-shrink-0" href="/courses">${i.t("footer.allCourses")} <i class="bi bi-arrow-right ms-1" aria-hidden="true"></i></a>
                <a class="btn btn-outline-light flex-shrink-0" href="/expert">${i.t("footer.aboutExpert")}</a>
            </div>
        </div>
    </section>

</@l.main>
