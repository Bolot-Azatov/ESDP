<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "certificate.verify.title"/></#assign>

<@l.main title=pageTitle redesign=true pages=true>

    <header class="page-head">
        <div class="container">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/"><@spring.message "course.crumbs.home"/></a></li>
                    <li class="breadcrumb-item active" aria-current="page">${pageTitle}</li>
                </ol>
            </nav>
            <h1>${pageTitle}</h1>
        </div>
    </header>

    <section class="section section--gray py-5">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-lg-8 col-xl-6">
                    <#if certificate??>
                        <article class="panel verify-card">
                            <div class="be-alert be-alert--success mb-4" role="status">
                                <i class="bi bi-patch-check-fill flex-shrink-0"></i>
                                <span><@spring.message "certificate.verify.valid"/></span>
                            </div>

                            <dl class="verify-details mb-4">
                                <div class="verify-detail">
                                    <dt><@spring.message "certificate.verify.student"/></dt>
                                    <dd>${certificate.studentName}</dd>
                                </div>
                                <div class="verify-detail">
                                    <dt><@spring.message "certificate.verify.course"/></dt>
                                    <dd>${certificate.courseTitle}</dd>
                                </div>
                                <div class="verify-detail">
                                    <dt><@spring.message "certificate.verify.date"/></dt>
                                    <dd>${certificate.issuedDate}</dd>
                                </div>
                            </dl>

                            <div class="d-flex flex-wrap gap-2">
                                <a href="/courses" class="btn btn-primary">
                                    <@spring.message "error.catalog"/> <i class="bi bi-arrow-right ms-1"></i>
                                </a>
                                <a href="/" class="btn btn-outline-primary">
                                    <@spring.message "error.home"/>
                                </a>
                            </div>
                        </article>
                    <#else>
                        <div class="be-empty">
                            <div class="status-icon status-icon--danger mb-3">
                                <svg class="draw-icon" viewBox="0 0 52 52" aria-hidden="true">
                                    <path d="M17 17 L35 35"/>
                                    <path d="M35 17 L17 35"/>
                                </svg>
                            </div>
                            <h2 class="h4 mb-3"><@spring.message "certificate.verify.notFound"/></h2>
                            <div class="d-flex flex-wrap justify-content-center gap-2">
                                <a href="/" class="btn btn-primary"><@spring.message "error.home"/></a>
                                <a href="/courses" class="btn btn-outline-primary"><@spring.message "error.catalog"/></a>
                            </div>
                        </div>
                    </#if>
                </div>
            </div>
        </div>
    </section>

</@l.main>