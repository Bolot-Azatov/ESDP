<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<@c.cabinet title=c.t("cabinet.menu.certificates") active="certificates" redesign=true>

    <#if certificates?has_content || pending?has_content>
        <#list certificates as certificate>
            <section class="panel mb-3">
                <div class="cert-card">
                    <div class="certificate">
                        <div class="certificate__shine"></div>
                        <div class="certificate__top">
                            <span><i class="bi bi-diagram-3-fill"></i> Brain Ecology</span>
                            <span>№ ${certificate.certificateNumber}</span>
                        </div>
                        <div class="certificate__title">
                            <small>${c.t("cabinet.certificates.badge")}</small>
                            <b>${certificate.courseTitle}</b>
                            <#if currentUser??>
                                <span>${(currentUser.firstName)!""} ${(currentUser.lastName)!""}</span>
                            </#if>
                        </div>
                        <div class="certificate__bottom">
                            <div class="certificate__line">${f.date(certificate.issuedDate)}</div>
                            <div class="certificate__seal"><i class="bi bi-award"></i></div>
                            <div class="certificate__line"></div>
                        </div>
                    </div>
                    <div>
                        <span class="tag tag--success mb-2"><i class="bi bi-check2"></i> ${c.t("cabinet.certificates.date")}: ${f.date(certificate.issuedDate)}</span>
                        <h2 class="h4">${certificate.courseTitle}</h2>
                        <p class="text-secondary mb-3">${c.t("cabinet.certificates.number")}: ${certificate.certificateNumber}</p>
                        <a class="btn btn-primary" href="/cabinet/certificates/${certificate.id?c}/pdf">
                            <i class="bi bi-download me-1"></i> ${c.t("cabinet.certificates.download")}
                        </a>
                    </div>
                </div>
            </section>
        </#list>
        <#list pending as p>
            <section class="panel mb-3">
                <div class="cert-card">
                    <div class="certificate" style="filter:grayscale(1);opacity:.55">
                        <div class="certificate__top">
                            <span><i class="bi bi-diagram-3-fill"></i> Brain Ecology</span>
                            <span>№ —</span>
                        </div>
                        <div class="certificate__title">
                            <small>${c.t("cabinet.certificates.badge")}</small>
                            <b>${p.courseTitle}</b>
                            <#if currentUser??>
                                <span>${(currentUser.firstName)!""} ${(currentUser.lastName)!""}</span>
                            </#if>
                        </div>
                        <div class="certificate__bottom">
                            <div class="certificate__line"></div>
                            <div class="certificate__seal"><i class="bi bi-lock"></i></div>
                            <div class="certificate__line"></div>
                        </div>
                    </div>
                    <div>
                        <span class="tag mb-2">${c.t("cabinet.certificates.pending")}</span>
                        <h2 class="h4">${p.courseTitle}</h2>
                        <p class="text-secondary">${c.t("cabinet.certificates.empty")}</p>
                        <ul class="req-check mb-3">
                            <li><i class="bi <#if p.lessonsDone>bi-check-circle-fill<#else>bi-circle</#if>"></i> ${c.t("cabinet.certificates.reqLessons", p.completedLessons, p.requiredLessons)}</li>
                            <li><i class="bi bi-check-circle-fill"></i> ${c.t("cabinet.certificates.reqAccess")}</li>
                        </ul>
                        <div class="be-progress mb-3"><span class="be-progress__fill" data-progress="${p.percent?c}" style="width:0"></span></div>
                        <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.home.continue")} <i class="bi bi-arrow-right ms-1"></i></a>
                    </div>
                </div>
            </section>
        </#list>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-award"></i></div>
            <h3 class="h4">${c.t("cabinet.certificates.empty")}</h3>
            <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
