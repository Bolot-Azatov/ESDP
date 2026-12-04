<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/format.ftlh" as f>

<@l.main title=article.title redesign=true styles=["/css/redesign/knowledge.css"] scripts=["/js/redesign/article.js"]>
    <div class="read-progress" id="readProgress"></div>

    <header class="page-head">
        <div class="container">
            <nav aria-label="<@spring.message "blog.page.title"/>">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                    <li class="breadcrumb-item"><a href="/blog"><@spring.message "blog.page.title"/></a></li>
                    <#if article.rubric??>
                        <li class="breadcrumb-item">
                            <a href="/blog?rubric=${article.rubric.name()}"><@spring.message "blog.rubric." + article.rubric.name()/></a>
                        </li>
                    </#if>
                    <li class="breadcrumb-item active" aria-current="page">${article.title}</li>
                </ol>
            </nav>
            <#if article.rubric??>
                <a href="/blog?rubric=${article.rubric.name()}" class="tag tag--blue mt-3 text-decoration-none">
                    <@spring.message "blog.rubric." + article.rubric.name()/>
                </a>
            </#if>
            <h1>${article.title}</h1>
            <div class="post-meta">
                <#if article.publishedAt??>
                    <span><i class="bi bi-calendar3 me-1"></i>${f.date(article.publishedAt)}</span>
                </#if>
                <span><i class="bi bi-clock me-1"></i>${((article.content!"")?word_list?size / 180)?ceiling} <@spring.message "blog.article.minutesRead"/></span>
            </div>
        </div>
    </header>

    <section class="section pt-5">
        <div class="container">
            <div class="article-layout">
                <article class="article-body" data-article>
                    <#if article.coverUrl?has_content>
                        <img class="article-cover" src="${article.coverUrl}" alt="">
                    </#if>
                    <#if article.summary?has_content>
                        <p class="lead-in">${article.summary}</p>
                    </#if>
                    <div data-zoomable>${contentHtml?no_esc}</div>
                    <div class="disclaimer mt-4"><i class="bi bi-info-circle text-primary fs-5"></i> <@spring.message "blog.article.disclaimer"/></div>
                </article>
                <aside class="article-side">
                    <nav class="toc panel p-3" data-toc hidden aria-label="<@spring.message "blog.article.toc"/>">
                        <b class="d-block mb-2 small text-uppercase text-secondary"><@spring.message "blog.article.toc"/></b>
                        <div data-toc-list></div>
                    </nav>
                    <div class="panel p-3">
                        <b class="d-block mb-2 small text-uppercase text-secondary"><@spring.message "blog.article.share"/></b>
                        <div class="share-row">
                            <a href="${telegramShareUrl!'#'}" target="_blank" rel="noopener noreferrer" aria-label="Telegram">
                                <i class="bi bi-telegram"></i>
                            </a>
                            <a href="${whatsappShareUrl!'#'}" target="_blank" rel="noopener noreferrer" aria-label="WhatsApp">
                                <i class="bi bi-whatsapp"></i>
                            </a>
                            <button type="button"
                                    data-copy-link="${shareUrl!''}"
                                    data-copied-label="<@spring.message "blog.article.copied"/>"
                                    aria-label="<@spring.message "blog.article.copyLink"/>"
                                    title="<@spring.message "blog.article.copyLink"/>">
                                <i class="bi bi-link-45deg"></i>
                            </button>
                        </div>
                    </div>
                    <a href="/courses" class="panel p-3 text-decoration-none d-block" style="background:var(--be-blue-50)">
                        <b class="d-block text-primary"><@spring.message "blog.article.coursesTitle"/></b>
                        <small class="text-secondary"><@spring.message "blog.article.coursesText"/></small>
                    </a>
                    <a href="/blog" class="btn btn-outline-primary"><i class="bi bi-arrow-left me-1"></i><@spring.message "blog.article.back"/></a>
                </aside>
            </div>
        </div>
    </section>

    <#if related?has_content>
        <#assign relatedIcons = ["bi-lightbulb", "bi-moon-stars", "bi-activity"]>
        <#assign relatedGradients = ["", "post-card__img--3", "post-card__img--2"]>
        <section class="section pt-0">
            <div class="container">
                <h2 class="section-title mb-4"><@spring.message "blog.article.related"/></h2>
                <div class="row g-4">
                    <#list related as post>
                        <div class="col-md-4" data-reveal style="--d:${(post?index * 0.06)?c}s">
                            <a href="/blog/${post.id?c}" class="post-card">
                                <div class="post-card__img ${relatedGradients[post?index % 3]}">
                                    <#if post.coverUrl?has_content>
                                        <img src="${post.coverUrl}" alt="">
                                    <#else>
                                        <i class="bi ${relatedIcons[post?index % 3]}"></i>
                                    </#if>
                                </div>
                                <div class="post-card__body">
                                    <h3>${post.title}</h3>
                                    <div class="post-meta">
                                        <span><i class="bi bi-clock me-1"></i>${((post.content!"")?word_list?size / 180)?ceiling} <@spring.message "blog.article.minutes"/></span>
                                    </div>
                                </div>
                            </a>
                        </div>
                    </#list>
                </div>
            </div>
        </section>
    </#if>
</@l.main>
