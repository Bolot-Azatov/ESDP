<#import "/spring.ftl" as spring>
<#import "macros/i18n.ftlh" as i>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>
<#import "macros/corporate-form.ftlh" as cf>

<#assign pageTitle><@spring.message "home.page.title"/></#assign>

<@l.main title=pageTitle redesign=true styles=["/css/redesign/public.css"] scripts=["/js/redesign/home.js"]>

    <header class="hero" id="top">
        <canvas class="hero__canvas" id="neuralCanvas" aria-hidden="true"></canvas>
        <div class="container">
            <div class="row align-items-center g-4 g-lg-5">
                <div class="col-lg-7">
                    <span class="hero__chip"><span class="dot"></span> <@spring.message "home.hero.chip"/></span>
                    <h1 class="hero__title" id="heroTitle">
                        <span class="grad"><@spring.message "home.hero.titleFirst"/></span><br>
                        <@spring.message "home.hero.titleSecond"/>
                    </h1>
                    <p class="hero__lead"><@spring.message "home.hero.description"/></p>
                    <div class="d-flex flex-wrap gap-3 mt-4">
                        <a href="/courses" class="btn btn-light btn-lg text-primary">
                            <@spring.message "home.hero.button"/> <i class="bi bi-arrow-right ms-1"></i>
                        </a>
                        <a href="#method" class="btn btn-outline-light btn-lg"><@spring.message "home.hero.howItWorks"/></a>
                    </div>
                    <div class="row hero__stats g-4">
                        <div class="col-12 col-sm-4"><b><@spring.message "home.hero.stat1.value"/></b><span><@spring.message "home.hero.stat1.label"/></span></div>
                        <div class="col-12 col-sm-4"><b><@spring.message "home.hero.stat2.value"/></b><span><@spring.message "home.hero.stat2.label"/></span></div>
                        <div class="col-12 col-sm-4"><b><i class="bi bi-person-check me-2"></i><@spring.message "home.hero.stat3.value"/></b><span><@spring.message "home.hero.stat3.label"/></span></div>
                    </div>
                </div>
                <div class="col-lg-5 d-none d-lg-block">
                    <div class="hero__visual" id="heroVisual">
                        <div class="hero__orb"><div class="hero__orb-core"><i class="bi bi-lightbulb"></i></div></div>
                        <div class="glass hero__float hero__float--1" data-depth="20">
                            <i class="bi bi-moon-stars"></i>
                            <div><b><@spring.message "home.hero.card1.title"/></b><small><@spring.message "home.hero.card1.label"/></small></div>
                        </div>
                        <div class="glass hero__float hero__float--2" data-depth="35">
                            <i class="bi bi-activity"></i>
                            <div><b><@spring.message "home.hero.card2.title"/></b><small><@spring.message "home.hero.card2.label"/></small></div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
        <a href="#mission" class="scroll-cue" aria-label="<@spring.message "home.hero.scroll"/>"></a>
    </header>

    <section class="section" id="mission">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-center">
                <div class="col-lg-5" data-reveal="left">
                    <span class="eyebrow"><@spring.message "home.mission.eyebrow"/></span>
                    <h2 class="section-title"><@spring.message "home.mission.title"/></h2>
                    <div class="mission-quote mt-4">
                        <p class="fs-5 mb-0"><@spring.message "home.mission.description"/></p>
                    </div>
                </div>
                <div class="col-lg-7">
                    <div class="row g-4">
                        <div class="col-md-4" data-reveal style="--d:.05s">
                            <div class="mission-tile">
                                <div class="icon-badge"><i class="bi bi-book"></i></div>
                                <h3 class="h5"><@spring.message "home.mission.education.title"/></h3>
                                <p class="text-secondary mb-0"><@spring.message "home.mission.education.description"/></p>
                            </div>
                        </div>
                        <div class="col-md-4" data-reveal style="--d:.15s">
                            <div class="mission-tile">
                                <div class="icon-badge"><i class="bi bi-bicycle"></i></div>
                                <h3 class="h5"><@spring.message "home.mission.practice.title"/></h3>
                                <p class="text-secondary mb-0"><@spring.message "home.mission.practice.description"/></p>
                            </div>
                        </div>
                        <div class="col-md-4" data-reveal style="--d:.25s">
                            <div class="mission-tile">
                                <div class="icon-badge"><i class="bi bi-chat-heart"></i></div>
                                <h3 class="h5 mission-tile__title"><@spring.message "home.mission.support.title"/></h3>
                                <p class="text-secondary mb-0"><@spring.message "home.mission.support.description"/></p>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <#assign directionMeta = {
        "recovery": {"icon": "bi-arrow-counterclockwise", "points": 4},
        "wellness": {"icon": "bi-flower1", "points": 3},
        "development": {"icon": "bi-graph-up-arrow", "points": 3}
    }>
    <#assign homeDirections = [{"code": "brain", "title": "", "icon": "bi-cpu", "points": 0, "courses": [], "fixed": true}]>
    <#list directions![] as item>
        <#assign meta = directionMeta[item.code()]!{"icon": "bi-journal-bookmark", "points": 0}>
        <#assign homeDirections = homeDirections + [{"code": item.code(), "title": item.title(), "icon": meta.icon, "points": meta.points, "courses": item.courses(), "fixed": false}]>
    </#list>

    <section class="section section--gray" id="directions">
        <div class="container">
            <div class="text-center mb-5" data-reveal>
                <span class="eyebrow"><@spring.message "home.directions.eyebrow"/></span>
                <h2 class="section-title"><@spring.message "home.directions.title"/></h2>
            </div>
            <div class="row g-4 align-items-stretch">
                <div class="col-lg-5" data-reveal="left">
                    <div class="nav flex-column dir-tabs gap-2" role="tablist">
                        <#list homeDirections as direction>
                            <button class="nav-link<#if direction?is_first> active</#if>" data-bs-toggle="pill"
                                    data-bs-target="#dir-${direction.code}" type="button" role="tab"
                                    aria-selected="${direction?is_first?c}">
                                <span class="num">0${direction?counter}</span>
                                ${i.textOr("home.directions." + direction.code + ".title", direction.title)}
                                <i class="bi bi-arrow-right arr"></i>
                            </button>
                        </#list>
                    </div>
                </div>
                <div class="col-lg-7" data-reveal="right">
                    <div class="tab-content h-100">
                        <#list homeDirections as direction>
                            <div class="tab-pane fade h-100<#if direction?is_first> show active</#if>" id="dir-${direction.code}" role="tabpanel">
                                <div class="dir-panel h-100">
                                    <i class="bi ${direction.icon} dir-panel__bg"></i>
                                    <div class="dir-panel__icon"><i class="bi ${direction.icon}"></i></div>
                                    <h3 class="h2">${i.textOr("home.directions." + direction.code + ".title", direction.title)}</h3>
                                    <p class="fs-5 opacity-75">${i.textOr("home.directions." + direction.code + ".description", "")}</p>
                                    <#if direction.points gt 0>
                                        <ul>
                                            <#list 1..direction.points as point>
                                                <li><@spring.message "home.directions." + direction.code + ".point" + point/></li>
                                            </#list>
                                        </ul>
                                    </#if>
                                    <#if direction.courses?has_content>
                                        <div class="dir-panel__courses">
                                            <#list direction.courses as course>
                                                <a href="/courses/${course.id?c}" class="dir-panel__course">
                                                    <i class="bi bi-journal-bookmark"></i> ${cardTitles[course.id?c]!course.title}
                                                </a>
                                            </#list>
                                        </div>
                                    <#elseif !direction.fixed>
                                        <p class="dir-panel__soon"><i class="bi bi-hourglass-split"></i> <@spring.message "home.directions.soon"/></p>
                                    </#if>
                                </div>
                            </div>
                        </#list>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="section" id="programs">
        <div class="container">
            <div class="d-flex flex-wrap justify-content-between align-items-end gap-3 mb-5" data-reveal>
                <div>
                    <span class="eyebrow"><@spring.message "home.programs.eyebrow"/></span>
                    <h2 class="section-title mb-0"><@spring.message "home.programs.title"/></h2>
                </div>
                <a href="/courses" class="btn btn-outline-primary"><@spring.message "footer.allCourses"/> <i class="bi bi-arrow-right ms-1"></i></a>
            </div>
            <#if courses?has_content>
                <div class="row g-4">
                    <#list courses as course>
                        <#assign activeModules = course.modules?filter(m -> m.isActive)?size>
                        <div class="col-lg-6" data-reveal style="--d:.${course?counter}s">
                            <article class="course-card" data-tilt>
                                <div class="course-card__glow"></div>
                                <#if course.coverUrl?has_content>
                                    <div class="course-card__cover course-card__cover--img">
                                        <img src="${course.coverUrl}" alt="${cardTitles[course.id?c]!course.title}" loading="lazy">
                                    </div>
                                <#else>
                                    <div class="course-card__cover<#if course?is_even_item> course-card__cover--alt</#if>"><i class="bi bi-journal-bookmark"></i></div>
                                </#if>
                                <div class="d-flex flex-wrap gap-2">
                                    <#if (course.sortOrder!0) gt 0><span class="tag tag--blue"><@spring.message "course.hero.course"/> ${course.sortOrder}</span></#if>
                                    <span class="tag"><i class="bi bi-collection"></i> ${f.modulesLabel(activeModules)}</span>
                                    <span class="tag"><i class="bi bi-person-check"></i> <@spring.message "home.programs.curator"/></span>
                                </div>
                                <h3>${cardTitles[course.id?c]!course.title}</h3>
                                <p class="text-secondary">${cardTexts[course.id?c]!""}</p>
                                <#if activeModules gt 0>
                                    <div class="module-dots">
                                        <#list 1..[activeModules, 12]?min as dot><span style="--i:${dot}"></span></#list>
                                    </div>
                                </#if>
                                <div class="course-card__foot">
                                    <div class="course-card__price">
                                        <small><@spring.message "course.buy.price"/></small>${f.money(course.price, course.currency)}
                                    </div>
                                    <a href="/courses/${course.id?c}" class="btn btn-primary">
                                        <@spring.message "home.programs.details"/> <i class="bi bi-arrow-up-right ms-1"></i>
                                    </a>
                                </div>
                            </article>
                        </div>
                    </#list>
                </div>
            <#else>
                <div class="be-empty">
                    <div class="be-empty__icon"><i class="bi bi-journal-bookmark"></i></div>
                    <p class="mb-0"><@spring.message "catalog.page.empty"/></p>
                </div>
            </#if>
        </div>
    </section>

    <section class="section section--tint" id="method">
        <div class="container">
            <div class="text-center mx-auto mb-5" style="max-width: 720px" data-reveal>
                <span class="eyebrow"><@spring.message "home.method.eyebrow"/></span>
                <h2 class="section-title">Brain Ecology Learning System</h2>
                <p class="lead-muted"><@spring.message "home.method.description"/></p>
            </div>

            <#assign stepIcons = ["bi-clipboard2-pulse", "bi-play-circle", "bi-puzzle", "bi-arrow-repeat", "bi-trophy"]>

            <div class="method" id="methodBlock" data-reveal>
                <div class="method__track">
                    <div class="method__line"><span id="methodLine"></span></div>
                    <#list stepIcons as icon>
                        <#assign stepTitle><@spring.message "home.method.step" + icon?counter + ".title"/></#assign>
                        <#assign stepText><@spring.message "home.method.step" + icon?counter + ".description"/></#assign>
                        <button class="step-btn" type="button" data-step="${icon?index}" data-title="${stepTitle}" data-text="${stepText}">
                            <span class="step-btn__num"><i class="bi ${icon}"></i></span>
                            <span class="step-btn__title">${stepTitle}</span>
                        </button>
                    </#list>
                </div>
                <div class="method__detail">
                    <div class="method__detail-num" id="methodNum">01</div>
                    <div class="method__detail-body" id="methodBody">
                        <h3 class="h4 mb-1" id="methodTitle"><@spring.message "home.method.step1.title"/></h3>
                        <p class="text-secondary mb-0" id="methodText"><@spring.message "home.method.step1.description"/></p>
                        <div class="method__progress"><span id="methodProgress"></span></div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="section" id="expert">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-center">
                <div class="col-lg-5" data-reveal="zoom">
                    <div class="expert-photo">
                        <#if (expertPage.imageUrl)?has_content>
                            <img src="${expertPage.imageUrl}" alt="${expertPage.title}">
                        <#else>
                            <div class="expert-photo__ring"></div>
                            <div class="expert-photo__ring"></div>
                            <i class="bi bi-person"></i>
                        </#if>
                        <div class="expert-photo__caption">
                            <b class="d-block"><#if expertPage??>${expertPage.title}<#else><@spring.message "home.expert.name"/></#if></b>
                            <small><#if (expertPage.subtitle)?has_content>${expertPage.subtitle}<#else><@spring.message "home.expert.founder"/></#if></small>
                        </div>
                    </div>
                </div>
                <div class="col-lg-7" data-reveal="right">
                    <span class="eyebrow"><@spring.message "home.expert.eyebrow"/></span>
                    <h2 class="section-title"><@spring.message "home.expert.title"/></h2>
                    <p class="lead-muted mb-4"><#if (expertPage.summary)?has_content>${expertPage.summary}<#else><@spring.message "home.expert.description"/></#if></p>
                    <a href="/expert" class="btn btn-primary"><@spring.message "home.expert.details"/> <i class="bi bi-arrow-right ms-1"></i></a>
                </div>
            </div>
        </div>
    </section>

    <section class="section section--gray" id="results">
        <div class="container">
            <div class="mb-5" data-reveal>
                <span class="eyebrow"><@spring.message "home.results.eyebrow"/></span>
                <h2 class="section-title"><@spring.message "home.results.title"/></h2>
            </div>
            <#assign resultIcons = ["bi-cpu", "bi-list-check", "bi-stars"]>
            <div class="row g-4">
                <#list resultIcons as icon>
                    <div class="col-md-4" data-reveal style="--d:.${icon?counter}s">
                        <div class="result-card">
                            <div class="icon-badge"><i class="bi ${icon}"></i></div>
                            <span class="result-card__num">0${icon?counter}</span>
                            <p><@spring.message "home.results.result" + icon?counter/></p>
                        </div>
                    </div>
                </#list>
            </div>
            <div class="disclaimer mt-4" data-reveal>
                <i class="bi bi-info-circle text-primary fs-5"></i> <@spring.message "home.results.disclaimer"/>
            </div>
        </div>
    </section>

    <section class="section" id="corporate">
        <div class="container">
            <div class="corp" data-reveal="zoom">
                <div class="row g-4 g-lg-5 align-items-center">
                    <div class="col-lg-5">
                        <span class="eyebrow text-white-50"><@spring.message "home.corporate.eyebrow"/></span>
                        <h2 class="section-title"><@spring.message "home.corporate.title"/></h2>
                        <p class="opacity-75"><@spring.message "home.corporate.description"/></p>
                        <ul class="list-unstyled corp__features mt-4">
                            <li><i class="bi bi-people"></i> <@spring.message "home.corporate.feature1"/></li>
                            <li><i class="bi bi-person-badge"></i> <@spring.message "home.corporate.feature2"/></li>
                            <li><i class="bi bi-bar-chart-line"></i> <@spring.message "home.corporate.feature3"/></li>
                        </ul>
                    </div>
                    <div class="col-lg-7">
                        <@cf.form courses=(corporateCourses!courses![])/>
                    </div>
                </div>
            </div>
        </div>
    </section>

</@l.main>
