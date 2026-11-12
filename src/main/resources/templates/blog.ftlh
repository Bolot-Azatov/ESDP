<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/pagination.ftlh" as pg>
<#import "macros/format.ftlh" as f>

<#assign pageTitle><@spring.message "blog.page.title"/></#assign>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/blog.css">

    <section class="section">
        <div class="wrap">

            <h1 class="h2"><@spring.message "blog.page.title"/></h1>
            <p class="blog-lead"><@spring.message "blog.page.lead"/></p>

            <#if page.content?has_content>

                <div class="blog-grid">
                    <#list page.content as article>
                        <a class="card blog-card" href="/blog/${article.id?c}">
                            <#if article.coverUrl?has_content>
                                <img class="blog-card__cover" src="${article.coverUrl}" alt="${article.title}">
                            </#if>
                            <div class="blog-card__body">
                                <#if article.publishedAt??>
                                    <time class="blog-card__date">${f.date(article.publishedAt)}</time>
                                </#if>
                                <h2 class="blog-card__title">${article.title}</h2>
                                <#if article.summary?has_content>
                                    <p class="blog-card__summary">${article.summary}</p>
                                </#if>
                                <span class="blog-card__more"><@spring.message "blog.card.read"/> →</span>
                            </div>
                        </a>
                    </#list>
                </div>

                <@pg.pager page=page url="/blog" extra=""/>

            <#else>
                <p><@spring.message "blog.page.empty"/></p>
            </#if>

        </div>
    </section>
</@l.main>
