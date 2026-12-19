<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>

<@c.cabinet title=c.t("cabinet.home.title") active="home" redesign=true>

    <#if hasCourses>
        <div class="hello">
            <div>
                <h2>${c.t("cabinet.home.hello", (currentUser.firstName)!"")}</h2>
                <p>${.now?string("EEEE, d MMMM")?cap_first}</p>
            </div>
        </div>

        <section class="continue-card mb-4">
            <div class="row g-4 align-items-end position-relative" style="z-index:1">
                <div class="col-md-8">
                    <span class="eyebrow mb-2">${c.t("cabinet.home.learning")}</span>
                    <p class="mb-2 opacity-75">${c.t("cabinet.home.hint")}</p>
                    <h3>${courseTitle}</h3>
                    <#if lastItem??>
                        <p class="continue-card__module mb-3">
                            <i class="bi bi-collection me-1"></i> ${c.t("cabinet.home.module", moduleNumber, moduleCount)}
                        </p>
                    </#if>
                    <div class="be-progress mb-2" role="progressbar" aria-valuenow="${percent?c}" aria-valuemin="0" aria-valuemax="100">
                        <span class="be-progress__fill" data-progress="${percent?c}" style="width:0"></span>
                    </div>
                    <small class="opacity-75">${c.t("cabinet.progress", percent)}</small>
                </div>
                <div class="col-md-4 text-md-end">
                    <div class="continue-card__pct mb-3">${percent}%</div>
                    <#if lastItem??>
                        <a href="/learn/${course.id?c}/lessons/${lastItem.id?c}" class="btn btn-light text-primary btn-lg d-inline-flex align-items-center justify-content-center gap-1">
                            <span>${c.t("cabinet.home.continue")}</span> <i class="bi bi-play-fill"></i>
                        </a>
                    <#else>
                        <p class="opacity-75 mb-0">${c.t("cabinet.materials.soon")}</p>
                    </#if>
                </div>
            </div>
        </section>

        <div class="row g-3">
            <div class="col-xl-6">
                <section class="panel h-100" data-reveal>
                    <h3 class="panel__title">${c.t("cabinet.today.title")}</h3>
                    <#if todayTasks?has_content>
                        <ul class="today-list">
                            <#list todayTasks as task>
                                <li<#if task.completed> class="is-done"</#if>>
                                    <span class="today-list__check"><i class="bi bi-check-lg"></i></span>
                                    <div><b>${task.text}</b></div>
                                    <#if !task.completed>
                                        <a href="${task.url}" class="btn btn-sm btn-outline-primary">${c.t("cabinet.courses.open")}</a>
                                    </#if>
                                </li>
                            </#list>
                        </ul>
                    <#else>
                        <div class="be-alert be-alert--success mb-0">
                            <i class="bi bi-check-circle"></i>
                            <span>${c.t("cabinet.today.allDone")}</span>
                        </div>
                    </#if>
                </section>
            </div>
            <div class="col-xl-6">
                <div class="row g-3 h-100">
                    <div class="col-sm-6" data-reveal style="--d:.05s">
                        <a href="/cabinet/practices" class="section-tile">
                            <div class="icon-badge"><i class="bi bi-clipboard-check"></i></div>
                            <b>${c.t("cabinet.menu.practices")}</b>
                            <small>${c.t("cabinet.home.tile.practices")}</small>
                            <#if revisionCount gt 0 || reviewCount gt 0>
                                <span class="section-tile__value">${c.t("cabinet.home.tile.practicesValue", revisionCount, reviewCount)}</span>
                            </#if>
                        </a>
                    </div>
                    <div class="col-sm-6" data-reveal style="--d:.1s">
                        <a href="/cabinet/messages" class="section-tile">
                            <div class="icon-badge"><i class="bi bi-chat-heart"></i></div>
                            <b>${c.t("cabinet.menu.messages")}</b>
                            <small>${c.t("cabinet.home.tile.messages")}</small>
                            <#if answeredCount gt 0>
                                <span class="section-tile__value">${c.t("cabinet.home.newAnswers." + f.pluralForm(answeredCount), answeredCount)}</span>
                            </#if>
                        </a>
                    </div>
                    <div class="col-sm-6" data-reveal style="--d:.15s">
                        <a href="/cabinet/progress" class="section-tile">
                            <div class="icon-badge"><i class="bi bi-graph-up-arrow"></i></div>
                            <b>${c.t("cabinet.menu.progress")}</b>
                            <small>${c.t("cabinet.home.tile.progress")}</small>
                        </a>
                    </div>
                    <div class="col-sm-6" data-reveal style="--d:.2s">
                        <a href="/cabinet/materials" class="section-tile">
                            <div class="icon-badge"><i class="bi bi-collection"></i></div>
                            <b>${c.t("cabinet.menu.materials")}</b>
                            <small>${c.t("cabinet.home.tile.materials")}</small>
                        </a>
                    </div>
                </div>
            </div>
        </div>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-journal-bookmark"></i></div>
            <h3 class="h4">${c.t("cabinet.courses.empty")}</h3>
            <a href="/courses" class="btn btn-primary">${c.t("cabinet.courses.browse")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>