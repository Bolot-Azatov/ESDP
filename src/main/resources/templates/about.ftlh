<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "about.page.title"/></#assign>

<@l.main title=pageTitle>

    <section class="section" id="mission">
        <div class="wrap split">

            <div class="split__head">

                <span class="eyebrow">
                    <@spring.message "about.mission.eyebrow"/>
                </span>

                <h2 class="h2">
                    <@spring.message "about.mission.title"/>
                </h2>

            </div>

            <div class="split__body">
                <p class="lead">
                    <@spring.message "about.mission.description"/>
                </p>
            </div>

        </div>
    </section>


    <section class="section section--soft" id="method">
        <div class="wrap">

            <div class="section__head">

                <span class="eyebrow">
                    <@spring.message "about.method.eyebrow"/>
                </span>

                <h2 class="h2">
                    Brain Ecology Learning System
                </h2>

                <p class="lead">
                    <@spring.message "about.method.description"/>
                </p>

            </div>

            <ol class="steps">

                <li class="step">
                    <span class="step__num">1</span>
                    <b><@spring.message "about.method.step1.title"/></b>
                    <span><@spring.message "about.method.step1.description"/></span>
                </li>

                <li class="step">
                    <span class="step__num">2</span>
                    <b><@spring.message "about.method.step2.title"/></b>
                    <span><@spring.message "about.method.step2.description"/></span>
                </li>

                <li class="step">
                    <span class="step__num">3</span>
                    <b><@spring.message "about.method.step3.title"/></b>
                    <span><@spring.message "about.method.step3.description"/></span>
                </li>

                <li class="step">
                    <span class="step__num">4</span>
                    <b><@spring.message "about.method.step4.title"/></b>
                    <span><@spring.message "about.method.step4.description"/></span>
                </li>

                <li class="step step--dark">
                    <span class="step__num">5</span>
                    <b><@spring.message "about.method.step5.title"/></b>
                    <span><@spring.message "about.method.step5.description"/></span>
                </li>

            </ol>

        </div>
    </section>


    <section class="section" id="values">
        <div class="wrap">

            <div class="section__head">

                <span class="eyebrow">
                    <@spring.message "about.values.eyebrow"/>
                </span>

                <h2 class="h2">
                    <@spring.message "about.values.title"/>
                </h2>

            </div>

            <div class="grid grid--3">

                <article class="card">
                    <h3><@spring.message "about.values.science.title"/></h3>
                    <p><@spring.message "about.values.science.description"/></p>
                </article>

                <article class="card">
                    <h3><@spring.message "about.values.care.title"/></h3>
                    <p><@spring.message "about.values.care.description"/></p>
                </article>

                <article class="card">
                    <h3><@spring.message "about.values.support.title"/></h3>
                    <p><@spring.message "about.values.support.description"/></p>
                </article>

            </div>

        </div>
    </section>

</@l.main>
