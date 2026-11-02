<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "expert.page.title"/></#assign>

<@l.main title=pageTitle>

    <section class="section" id="expert">

        <div class="wrap expert">

            <div class="expert__photo">

                <img src="/css/images/expert-placeholder.svg"
                     alt="<@spring.message 'expert.photo.alt'/>">

                <div class="expert__caption">

                    <b>
                        <@spring.message "expert.profile.name"/>
                    </b>

                    <span>
                        <@spring.message "expert.profile.founder"/>
                    </span>

                </div>

            </div>


            <div class="expert__info">

                <span class="eyebrow">
                    <@spring.message "expert.page.eyebrow"/>
                </span>

                <h1 class="h2">
                    <@spring.message "expert.profile.title"/>
                </h1>

                <p class="lead">
                    <@spring.message "expert.profile.description"/>
                </p>


                <div class="grid grid--3">

                    <div class="tile">
                        <b class="big">
                            <@spring.message "expert.stats.years"/>
                        </b>
                        <span>
                            <@spring.message "expert.stats.practice"/>
                        </span>
                    </div>

                    <div class="tile">
                        <b class="big">[N]</b>
                        <span>
                            <@spring.message "expert.stats.students"/>
                        </span>
                    </div>

                    <div class="tile">
                        <b class="big">[N]</b>
                        <span>
                            <@spring.message "expert.stats.publications"/>
                        </span>
                    </div>

                </div>

            </div>

        </div>

    </section>


    <section class="section section--soft" id="biography">

        <div class="wrap split">

            <div class="split__head">

                <span class="eyebrow">
                    <@spring.message "expert.bio.eyebrow"/>
                </span>

                <h2 class="h2">
                    <@spring.message "expert.bio.title"/>
                </h2>

            </div>

            <div class="split__body">

                <p class="lead">
                    <@spring.message "expert.bio.education"/>
                </p>

                <p class="lead">
                    <@spring.message "expert.bio.experience"/>
                </p>

                <p class="lead">
                    <@spring.message "expert.bio.achievements"/>
                </p>

            </div>

        </div>

    </section>


    <section class="section" id="approach">

        <div class="wrap">

            <div class="section__head">

                <span class="eyebrow">
                    <@spring.message "expert.approach.eyebrow"/>
                </span>

                <h2 class="h2">
                    <@spring.message "expert.approach.title"/>
                </h2>

            </div>

            <div class="grid grid--3">

                <article class="card">

                    <h3>
                        <@spring.message "expert.approach.science.title"/>
                    </h3>

                    <p>
                        <@spring.message "expert.approach.science.description"/>
                    </p>

                </article>

                <article class="card">

                    <h3>
                        <@spring.message "expert.approach.personal.title"/>
                    </h3>

                    <p>
                        <@spring.message "expert.approach.personal.description"/>
                    </p>

                </article>

                <article class="card">

                    <h3>
                        <@spring.message "expert.approach.practice.title"/>
                    </h3>

                    <p>
                        <@spring.message "expert.approach.practice.description"/>
                    </p>

                </article>

            </div>

        </div>

    </section>

</@l.main>
