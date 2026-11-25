<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<@c.cabinet title=c.t("cabinet.menu.certificates") active="certificates" redesign=true>

    <#if certificates?has_content>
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
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-award"></i></div>
            <h3 class="h4">${c.t("cabinet.certificates.empty")}</h3>
            <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
