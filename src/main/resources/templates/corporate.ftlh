<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "corporate.page.title"/></#assign>

<@l.main title=pageTitle>

    <section class="section" id="corporate-page">
        <div class="wrap">

            <div class="section__head">
                <span class="eyebrow">
                    <@spring.message "corporate.page.eyebrow"/>
                </span>
                <h1 class="h2">
                    <@spring.message "corporate.page.title"/>
                </h1>
                <p class="lead">
                    <@spring.message "corporate.page.lead"/>
                </p>
            </div>

            <div class="grid grid--3">
                <article class="card feature">
                    <span class="feature__icon dot--blue">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                            <circle cx="9" cy="7" r="4"/>
                            <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                            <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                        </svg>
                    </span>
                    <h3><@spring.message "corporate.feature1.title"/></h3>
                    <p><@spring.message "corporate.feature1.desc"/></p>
                </article>

                <article class="card feature">
                    <span class="feature__icon dot--mint">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
                        </svg>
                    </span>
                    <h3><@spring.message "corporate.feature2.title"/></h3>
                    <p><@spring.message "corporate.feature2.desc"/></p>
                </article>

                <article class="card feature">
                    <span class="feature__icon dot--sun">
                        <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                            <polyline points="14 2 14 8 20 8"/>
                            <line x1="16" y1="13" x2="8" y2="13"/>
                            <line x1="16" y1="17" x2="8" y2="17"/>
                            <polyline points="10 9 9 9 8 9"/>
                        </svg>
                    </span>
                    <h3><@spring.message "corporate.feature3.title"/></h3>
                    <p><@spring.message "corporate.feature3.desc"/></p>
                </article>
            </div>

            <div class="corp" style="margin-top: 40px;">
                <div class="corp__text">
                    <span class="eyebrow eyebrow--light">
                        <@spring.message "corporate.action.eyebrow"/>
                    </span>
                    <h2 class="h2">
                        <@spring.message "corporate.action.title"/>
                    </h2>
                    <p>
                        <@spring.message "corporate.action.desc"/>
                    </p>
                </div>
                <div class="corp__list">
                    <a href="/contacts" class="btn btn--primary btn--block">
                        <@spring.message "corporate.action.btn"/>
                    </a>
                </div>
            </div>

        </div>
    </section>

</@l.main>