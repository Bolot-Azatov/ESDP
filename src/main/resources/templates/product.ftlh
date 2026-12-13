<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>
<#import "macros/payments.ftlh" as pay>

<#assign typeIcons = {"GUIDE": "bi-file-earmark-pdf", "INTENSIVE": "bi-lightning-charge", "WORKSHOP": "bi-people"}>
<#assign type = product.productType?string>

<@l.main title=product.title redesign=true styles=["/css/redesign/knowledge.css", "/css/redesign/course.css"]>
    <header class="page-head">
        <div class="container">
            <nav aria-label="<@spring.message "products.page.title"/>">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                    <li class="breadcrumb-item"><a href="/products"><@spring.message "products.page.title"/></a></li>
                    <li class="breadcrumb-item active" aria-current="page">${product.title}</li>
                </ol>
            </nav>
            <a href="/products?type=${type}" class="tag tag--blue mt-3 text-decoration-none"><@spring.message "products.type." + type/></a>
            <h1>${product.title}</h1>
        </div>
    </header>

    <section class="section pt-5">
        <div class="container">
            <div class="row g-4 align-items-start">
                <div class="col-lg-7">
                    <article class="article-body">
                        <h2 class="mt-0"><@spring.message "product.page.about"/></h2>
                        <div data-zoomable>${descriptionHtml?no_esc}</div>
                    </article>
                </div>
                <div class="col-lg-5">
                    <aside class="buy-card" data-reveal="zoom">
                        <#if product.coverUrl?has_content>
                            <div class="buy-card__cover course-card__cover--img"><img src="${product.coverUrl}" alt="${product.title}"></div>
                        <#else>
                            <div class="buy-card__cover"><i class="bi ${typeIcons[type]}"></i></div>
                        </#if>
                        <div class="buy-card__body">
                            <div class="mb-3">
                                <div class="buy-card__label"><@spring.message "course.buy.price"/></div>
                                <div class="buy-card__price">${f.money(product.price, product.currency)}</div>
                            </div>

                            <#if owned>
                                <div class="access-badge"><i class="bi bi-check-circle-fill"></i> <@spring.message "product.buy.owned"/></div>
                                <#if hasFile>
                                    <a href="/cabinet/products/${product.id?c}/download" class="btn btn-primary btn-lg w-100 mb-2">
                                        <i class="bi bi-download me-1"></i> <@spring.message "product.buy.download"/>
                                    </a>
                                </#if>
                                <a href="/cabinet/materials" class="btn btn-outline-primary w-100"><@spring.message "product.buy.toMaterials"/></a>
                            <#elseif currentUser??>
                                <form method="post" action="/products/${product.id?c}/buy" data-single-submit>
                                    <#if _csrf??>
                                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                    </#if>
                                    <button type="submit" class="btn btn-primary btn-lg w-100 mb-2">
                                        <@spring.message "product.buy.buy"/> <i class="bi bi-bag-check ms-1"></i>
                                    </button>
                                </form>
                            <#else>
                                <a href="/products/${product.id?c}/buy" class="btn btn-primary btn-lg w-100 mb-2">
                                    <@spring.message "course.buy.loginBuy"/> <i class="bi bi-arrow-right ms-1"></i>
                                </a>
                                <p class="small text-secondary mb-2"><@spring.message "product.buy.loginHint"/></p>
                            </#if>

                            <#if !owned>
                                <p class="small text-secondary mb-2"><@spring.message "course.buy.offerNote"/> <a href="/legal/offer"><@spring.message "course.buy.offerLink"/></a></p>
                            </#if>
                            <@pay.logos/>

                            <#if !owned>
                                <ul class="buy-card__perks">
                                    <li><i class="bi ${hasFile?then("bi-file-earmark-arrow-down", "bi-envelope")}"></i> <#if hasFile><@spring.message "product.buy.fileNote"/><#else><@spring.message "product.buy.contactNote"/></#if></li>
                                </ul>
                            </#if>
                        </div>
                    </aside>
                </div>
            </div>
        </div>
    </section>
</@l.main>
