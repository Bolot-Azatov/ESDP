<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>

<@l.main title=article.title>
    <link rel="stylesheet" href="/css/content.css">
    <link rel="stylesheet" href="/css/blog.css">

    <section class="section">
        <div class="wrap article">

            <a class="article__back" href="/blog">← <@spring.message "blog.article.back"/></a>

            <#if article.publishedAt??>
                <time class="blog-card__date">${f.date(article.publishedAt)}</time>
            </#if>
            <h1 class="h2 article__title">${article.title}</h1>

            <#if article.summary?has_content>
                <p class="article__summary">${article.summary}</p>
            </#if>

            <#if article.coverUrl?has_content>
                <img class="article__cover" src="${article.coverUrl}" alt="${article.title}">
            </#if>

            <div class="content article__content">
                ${contentHtml?no_esc}
            </div>

        </div>
    </section>
</@l.main>
