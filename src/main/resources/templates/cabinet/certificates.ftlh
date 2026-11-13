<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>

<@c.cabinet
title=c.t("cabinet.menu.certificates")
active="certificates"
css="certificates.css">

    <#if certificates?has_content>

        <div class="certificate-grid">

            <#list certificates as certificate>

                <article class="card certificate-card">

                    <div class="certificate-card__heading">

                        <span class="certificate-card__icon"
                              aria-hidden="true">★</span>

                        <div>
                            <span class="eyebrow">
                                ${c.t("cabinet.certificates.badge")}
                            </span>

                            <h2 class="certificate-card__title">
                                ${certificate.courseTitle}
                            </h2>
                        </div>

                    </div>

                    <div class="certificate-card__details">

                        <p>
                            <span>
                                ${c.t("cabinet.certificates.number")}
                            </span>
                            <b>${certificate.certificateNumber}</b>
                        </p>

                        <p>
                            <span>
                                ${c.t("cabinet.certificates.date")}
                            </span>
                            <b>${f.date(certificate.issuedDate)}</b>
                        </p>

                    </div>

                    <#if certificate.pdfAvailable>

                        <a class="btn btn--primary certificate-card__download"
                           href="/cabinet/certificates/${certificate.id?c}/download">

                            ${c.t("cabinet.certificates.download")}

                        </a>

                    <#else>

                        <button type="button"
                                class="btn btn--primary certificate-card__download"
                                disabled>

                            ${c.t("cabinet.certificates.download")}

                        </button>

                        <p class="certificate-card__hint">
                            ${c.t("cabinet.certificates.pdfSoon")}
                        </p>

                    </#if>

                </article>

            </#list>

        </div>

    <#else>

        <div class="card certificate-empty">
            <p>${c.t("cabinet.certificates.empty")}</p>
        </div>

    </#if>

</@c.cabinet>