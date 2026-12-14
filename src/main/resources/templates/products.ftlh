<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>
<#import "macros/pagination.ftlh" as pg>

<#assign pageTitle><@spring.message "products.page.title"/></#assign>
<#assign typeIcons = {"GUIDE": "bi-file-earmark-pdf", "INTENSIVE": "bi-lightning-charge", "WORKSHOP": "bi-people"}>
<#assign typeCovers = {"GUIDE": "guide", "INTENSIVE": "intensive", "WORKSHOP": "workshop"}>
<#assign currentType = type!"">
<#assign typeExtra = (currentType == "")?then("", "type=" + currentType + "&")>

<@l.main title=pageTitle redesign=true styles=["/css/redesign/knowledge.css"]>
    <header class="page-head">
        <div class="container">
            <nav aria-label="<@spring.message "products.page.title"/>">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                    <li class="breadcrumb-item active" aria-current="page"><@spring.message "products.page.title"/></li>
                </ol>
            </nav>
            <h1><@spring.message "products.page.title"/></h1>
            <p class="page-head__lead"><@spring.message "products.page.lead"/></p>
        </div>
    </header>

    <section class="section pt-5">
        <div class="container">
            <div class="row g-3 mb-4">
                <#list ["GUIDE", "INTENSIVE", "WORKSHOP"] as type>
                    <div class="col-md-4" data-reveal style="--d:${(type?index * 0.06)?c}s">
                        <div class="type-explain">
                            <div class="icon-badge"><i class="bi ${typeIcons[type]}"></i></div>
                            <div>
                                <b><@spring.message "products.typePlural." + type/></b>
                                <p class="text-secondary small mb-0"><@spring.message "products.typeText." + type/></p>
                            </div>
                        </div>
                    </div>
                </#list>
            </div>

            <nav class="nav be-pills mb-4" aria-label="<@spring.message "products.filter.label"/>">
                <a class="nav-link<#if currentType == ""> active</#if>" href="/products"<#if currentType == ""> aria-current="page"</#if>><@spring.message "products.filter.all"/></a>
                <#list types![] as item>
                    <a class="nav-link<#if currentType == item?string> active</#if>" href="/products?type=${item?string}"<#if currentType == item?string> aria-current="page"</#if>><@spring.message "products.typePlural." + item?string/></a>
                </#list>
            </nav>

            <#if page.content?has_content>
                <div class="row g-4 mb-4">
                    <#list page.content as product>
                        <#assign type = product.productType?string>
                        <#assign text = (cardTexts[product.id?c])!product.description!"">
                        <div class="col-md-6 col-xl-4" data-reveal style="--d:${((product?index % 3) * 0.06)?c}s">
                            <article class="product-card">
                                <div class="product-card__cover product-card__cover--${typeCovers[type]}<#if product.coverUrl?has_content> product-card__cover--img</#if>">
                                    <#if product.coverUrl?has_content>
                                        <img src="${product.coverUrl}" alt="">
                                    <#else>
                                        <i class="bi ${typeIcons[type]}"></i>
                                    </#if>
                                    <span class="tag"><@spring.message "products.type." + type/></span>
                                </div>
                                <div class="product-card__body">
                                    <h3>${product.title}</h3>
                                    <#if text?has_content>
                                        <p class="product-card__text"><#if text?length gt 160>${text[0..159]}…<#else>${text}</#if></p>
                                    </#if>
                                    <div class="product-card__foot">
                                        <span class="product-card__price">${f.money(product.price, product.currency)}</span>
                                        <a href="/products/${product.id?c}" class="btn btn-sm btn-primary"><@spring.message "products.card.more"/> <i class="bi bi-arrow-up-right ms-1"></i></a>
                                    </div>
                                </div>
                            </article>
                        </div>
                    </#list>
                </div>

                <@pg.bePager page=page url="/products" extra=typeExtra/>
            <#else>
                <div class="be-empty">
                    <div class="be-empty__icon"><i class="bi bi-box-seam"></i></div>
                    <h3 class="h4"><@spring.message "products.page.empty"/></h3>
                    <p><@spring.message "products.page.emptyText"/></p>
                    <a href="/courses" class="btn btn-primary"><@spring.message "products.page.allCourses"/></a>
                </div>
            </#if>
        </div>
    </section>
</@l.main>
