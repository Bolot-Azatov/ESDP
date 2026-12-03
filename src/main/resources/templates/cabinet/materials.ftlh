<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.menu.materials") active="materials" redesign=true>

    <#if materials?has_content || products?has_content>
        <#if materials?has_content>
            <p class="cab-page-sub mt-0">${c.t("cabinet.materials.hint")}</p>

            <div class="row g-3">
                <#list materials as m>
                    <div class="col-sm-6 col-xl-4" data-reveal>
                        <article class="panel mat-card">
                            <div class="file-icon"><i class="bi bi-file-earmark-text"></i><span>PDF</span></div>
                            <h3>${m.itemTitle}</h3>
                            <small><i class="bi bi-journal-bookmark me-1"></i>${m.courseTitle}</small>
                            <small><i class="bi bi-collection me-1"></i>${m.moduleTitle}</small>
                            <a href="${m.downloadUrl}" class="btn btn-sm btn-outline-primary mt-auto align-self-start">
                                <i class="bi bi-download me-1"></i> ${c.t("cabinet.materials.download")}
                            </a>
                        </article>
                    </div>
                </#list>
            </div>
        </#if>

        <#if products?has_content>
            <h2 class="h5 fw-bold<#if materials?has_content> mt-4</#if> mb-3">${c.t("cabinet.materials.products")}</h2>
            <div class="row g-3">
                <#list products as p>
                    <div class="col-sm-6 col-xl-4" data-reveal>
                        <article class="panel mat-card">
                            <div class="file-icon"><i class="bi bi-file-earmark-pdf"></i><span>PDF</span></div>
                            <h3>${p.title}</h3>
                            <small><i class="bi bi-box-seam me-1"></i>${c.t("products.type." + p.productType?string)}</small>
                            <#if p.fileUrl?has_content>
                                <a href="/cabinet/products/${p.id?c}/download" class="btn btn-sm btn-outline-primary mt-auto align-self-start">
                                    <i class="bi bi-download me-1"></i> ${c.t("cabinet.materials.download")}
                                </a>
                            <#else>
                                <small class="text-secondary mt-auto">${c.t("cabinet.materials.productNoFile")}</small>
                            </#if>
                        </article>
                    </div>
                </#list>
            </div>
        </#if>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-file-earmark-arrow-down"></i></div>
            <p>${c.t("cabinet.materials.empty")}</p>
            <a href="/cabinet/courses" class="btn btn-primary">${c.t("cabinet.menu.courses")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
