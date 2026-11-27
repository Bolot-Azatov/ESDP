<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/pagination.ftlh" as pg>
<#import "macros/format.ftlh" as f>

<#assign pageTitle><@spring.message "blog.page.title"/></#assign>
<#assign icons = ["bi-lightbulb", "bi-moon-stars", "bi-activity"]>
<#assign gradients = ["", "post-card__img--3", "post-card__img--2"]>
<#assign currentRubric = selectedRubric!"">
<#assign rubricExtra = currentRubric?has_content?then("rubric=" + currentRubric + "&", "")>

<#macro postCover article index>
    <div class="post-card__img ${gradients[index % 3]}">
        <#if article.coverUrl?has_content>
            <img src="${article.coverUrl}" alt="">
        <#else>
            <i class="bi ${icons[index % 3]}"></i>
        </#if>
    </div>
</#macro>

<#macro postMeta article>
    <div class="post-meta">
        <#if article.publishedAt??>
            <span><i class="bi bi-calendar3 me-1"></i>${f.date(article.publishedAt)}</span>
        </#if>
        <span><i class="bi bi-clock me-1"></i>${((article.content!"")?word_list?size / 180)?ceiling} <@spring.message "blog.article.minutes"/></span>
    </div>
</#macro>

<@l.main title=pageTitle redesign=true styles=["/css/redesign/knowledge.css"]>
    <header class="page-head">
        <div class="container">
            <nav aria-label="<@spring.message "blog.page.title"/>">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                    <li class="breadcrumb-item active" aria-current="page"><@spring.message "blog.page.title"/></li>
                </ol>
            </nav>
            <h1><@spring.message "blog.page.title"/></h1>
            <p class="page-head__lead"><@spring.message "blog.page.lead"/></p>
        </div>
    </header>

    <section class="section pt-5">
        <div class="container">
            <#if rubrics?has_content>
                <nav class="nav be-pills mb-4" aria-label="<@spring.message "blog.page.title"/>">
                    <a class="nav-link<#if !currentRubric?has_content> active</#if>"
                       href="/blog"<#if !currentRubric?has_content> aria-current="page"</#if>>
                        <@spring.message "blog.rubric.all"/>
                    </a>
                    <#list rubrics as r>
                        <#assign rCode = r.name()>
                        <a class="nav-link<#if currentRubric == rCode> active</#if>"
                           href="/blog?rubric=${rCode}"<#if currentRubric == rCode> aria-current="page"</#if>>
                            <@spring.message "blog.rubric." + rCode/>
                        </a>
                    </#list>
                </nav>
            </#if>

            <#if page.content?has_content>
                <#assign posts = page.content>
                <#if page.number == 0 && !currentRubric?has_content>
                    <#assign featured = posts[0]>
                    <#assign posts = posts[1..]>
                    <a href="/blog/${featured.id?c}" class="post-card post-featured mb-4" data-reveal>
                        <@postCover article=featured index=0/>
                        <div class="post-card__body">
                            <div class="d-flex flex-wrap gap-2">
                                <span class="tag tag--dark"><@spring.message "blog.page.featured"/></span>
                                <#if featured.rubric??>
                                    <span class="tag tag--blue"><@spring.message "blog.rubric." + featured.rubric.name()/></span>
                                </#if>
                            </div>
                            <h2>${featured.title}</h2>
                            <#if featured.summary?has_content>
                                <p class="fs-5">${featured.summary}</p>
                            </#if>
                            <@postMeta article=featured/>
                        </div>
                    </a>
                </#if>

                <#if posts?has_content>
                    <div class="row g-4 mb-4">
                        <#list posts as article>
                            <div class="col-md-6 col-xl-4" data-reveal style="--d:${((article?index % 3) * 0.06)?c}s">
                                <a href="/blog/${article.id?c}" class="post-card">
                                    <@postCover article=article index=article?index + 1/>
                                    <div class="post-card__body">
                                        <#if article.rubric??>
                                            <span class="tag tag--blue align-self-start"><@spring.message "blog.rubric." + article.rubric.name()/></span>
                                        </#if>
                                        <h3>${article.title}</h3>
                                        <#if article.summary?has_content>
                                            <p>${article.summary}</p>
                                        </#if>
                                        <@postMeta article=article/>
                                    </div>
                                </a>
                            </div>
                        </#list>
                    </div>
                </#if>

                <@pg.bePager page=page url="/blog" extra=rubricExtra/>
            <#else>
                <div class="be-empty">
                    <div class="be-empty__icon"><i class="bi bi-journal-text"></i></div>
                    <#if currentRubric?has_content>
                        <h3 class="h4"><@spring.message "blog.page.emptyRubric"/></h3>
                        <a href="/blog" class="btn btn-primary"><@spring.message "blog.page.allArticles"/></a>
                    <#else>
                        <h3 class="h4"><@spring.message "blog.page.empty"/></h3>
                        <a href="/courses" class="btn btn-primary"><@spring.message "products.page.allCourses"/></a>
                    </#if>
                </div>
            </#if>
        </div>
    </section>
</@l.main>