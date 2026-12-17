<#import "layout.ftlh" as l>
<#import "macros/i18n.ftlh" as i>

<#macro text key>
    <#assign value = i.t(key)>
    <#if value?starts_with("[")>
        <span class="placeholder-text">${value}</span>
    <#else>
        ${value}
    </#if>
</#macro>

<#assign steps = [
{"num":"1", "icon":"bi-clipboard2-pulse"},
{"num":"2", "icon":"bi-play-circle"},
{"num":"3", "icon":"bi-puzzle"},
{"num":"4", "icon":"bi-arrow-repeat"},
{"num":"5", "icon":"bi-trophy"}
]>

<#assign values = [
{"key":"science", "icon":"bi-search-heart"},
{"key":"care", "icon":"bi-feather"},
{"key":"support", "icon":"bi-chat-heart"}
]>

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

    <section class="section" id="mission">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-center">
                <div class="col-lg-5" data-reveal="left">
                    <span class="eyebrow">${i.t("about.mission.eyebrow")}</span>
                    <h2 class="section-title">${i.t("about.mission.title")}</h2>
                    <a href="/expert" class="btn btn-outline-primary mt-2">${i.t("footer.aboutExpert")} <i class="bi bi-arrow-right ms-1"></i></a>
                </div>
                <div class="col-lg-7" data-reveal="right">
                    <div class="about-quote">
                        <#if page?? && page.html?has_content>
                            <div data-zoomable>${page.html?no_esc}</div>
                        <#else>
                            <p><@text key="about.mission.description"/></p>
                        </#if>
                    </div>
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
                        <h2 class="section-title">Brain Ecology Learning System</h2>
                        <p class="lead-muted"><#if (page.summary)?has_content>${page.summary}<#else><@text key="about.method.description"/></#if></p>
                        <a href="/courses" class="btn btn-primary mt-2">${i.t("footer.allCourses")} <i class="bi bi-arrow-right ms-1"></i></a>
                    </div>
                </div>
                <div class="col-lg-7">
                    <ol class="v-steps" data-v-steps>
                        <span class="v-steps__fill" aria-hidden="true"></span>
                        <#list steps as step>
                            <li class="v-step" data-reveal style="--d:${(step?index * 0.05)?c}s">
                                <span class="v-step__num"><i class="bi ${step.icon}"></i></span>
                                <div class="v-step__body">
                                    <b>${i.t("about.method.step" + step.num + ".title")}</b>
                                    <span>${i.t("about.method.step" + step.num + ".description")}</span>
                                </div>
                            </li>
                        </#list>
                    </ol>
                </div>
            </div>
        </div>
    </section>

    <section class="section" id="values">
        <div class="container">
            <div class="text-center mb-5" data-reveal>
                <span class="eyebrow">${i.t("about.values.eyebrow")}</span>
                <h2 class="section-title">${i.t("about.values.title")}</h2>
            </div>
            <div class="row g-4">
                <#list values as item>
                    <div class="col-md-4" data-reveal style="--d:${(item?index * 0.08)?c}s">
                        <div class="flip" tabindex="0">
                            <div class="flip__inner">
                                <div class="flip__face flip__front">
                                    <div class="icon-badge"><i class="bi ${item.icon}"></i></div>
                                    <h3>${i.t("about.values." + item.key + ".title")}</h3>
                                    <small><i class="bi bi-arrow-repeat"></i> ${i.t("home.programs.details")}</small>
                                </div>
                                <div class="flip__face flip__back">
                                    <h3 class="h5 mb-2">${i.t("about.values." + item.key + ".title")}</h3>
                                    <p><@text key="about.values." + item.key + ".description"/></p>
                                </div>
                            </div>
                        </div>
                    </div>
                </#list>
            </div>
        </div>
    </section>

    <section class="pb-5">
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
