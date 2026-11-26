<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/pagination.ftlh" as pg>

<#assign pageTitle><@spring.message "products.page.title"/></#assign>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/products.css">

    <section class="section">
        <div class="wrap">

            <h1 class="h2"><@spring.message "products.page.title"/></h1>
            <p class="products-lead"><@spring.message "products.page.lead"/></p>

            <#if page.content?has_content>

                <div class="grid grid--2">
                    <#list page.content as product>
                        <#assign text = (cardTexts[product.id?c])!product.description!"">

                        <article class="course-card ${(product?index % 2 == 0)?then('course-card--blue', 'course-card--mint')}">

                            <#if product.coverUrl?has_content>
                                <img class="product-card__cover" src="${product.coverUrl}" alt="${product.title}">
                            </#if>

                            <span class="tags">
                                <span class="tag"><@spring.message "products.type." + product.productType/></span>
                            </span>

                            <div>
                                <span class="course-card__title">${product.title}</span>
                                <#if text?has_content>
                                    <span class="course-card__text">
                                        <#if text?length gt 200>${text[0..199]}…<#else>${text}</#if>
                                    </span>
                                </#if>
                            </div>

                            <div class="course-card__foot">
                                <span class="course-card__price">${product.price} ${product.currency}</span>
                                <a href="/contacts" class="btn btn--primary course-card__btn">
                                    <@spring.message "products.card.more"/>
                                </a>
                            </div>
                        </article>
                    </#list>
                </div>

                <@pg.pager page=page url="/products" extra=""/>

            <#else>
                <p><@spring.message "products.page.empty"/></p>
            </#if>

        </div>
    </section>
</@l.main>