<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "home.page.title"/></#assign>

<@l.main title=pageTitle>

    <section class="hero">

        <div class="hero__panel">

            <span class="hero__chip">
                <@spring.message "home.hero.chip"/>
            </span>

            <h1 class="hero__title">
                <@spring.message "home.hero.titleFirst"/>
                <br>
                <@spring.message "home.hero.titleSecond"/>
            </h1>

            <p class="hero__lead">
                <@spring.message "home.hero.description"/>
            </p>

            <div class="hero__actions">
                <a href="/courses" class="btn btn--primary">
                    <@spring.message "home.hero.button"/>
                </a>
            </div>

            <div class="hero__stats">

                <div>
                    <b><@spring.message "home.hero.stat1.value"/></b>
                    <span><@spring.message "home.hero.stat1.label"/></span>
                </div>

                <div>
                    <b><@spring.message "home.hero.stat2.value"/></b>
                    <span><@spring.message "home.hero.stat2.label"/></span>
                </div>

                <div>
                    <b><@spring.message "home.hero.stat3.value"/></b>
                    <span><@spring.message "home.hero.stat3.label"/></span>
                </div>

            </div>
        </div>
    </section>


    <section class="section" id="mission">

        <div class="wrap split">

            <div class="split__head">
                <span class="eyebrow">
                    <@spring.message "home.mission.eyebrow"/>
                </span>
                <h2 class="h2">
                    <@spring.message "home.mission.title"/>
                </h2>
            </div>

            <div class="split__body">

                <p class="lead">
                    <@spring.message "home.mission.description"/>
                </p>

                <div class="grid grid--3">

                    <div class="tile">
                        <b><@spring.message "home.mission.education.title"/></b>
                        <span><@spring.message "home.mission.education.description"/></span>
                    </div>

                    <div class="tile">
                        <b><@spring.message "home.mission.practice.title"/></b>
                        <span><@spring.message "home.mission.practice.description"/></span>
                    </div>

                    <div class="tile">
                        <b><@spring.message "home.mission.support.title"/></b>
                        <span><@spring.message "home.mission.support.description"/></span>
                    </div>

                </div>

            </div>

        </div>
    </section>


    <section class="section section--soft" id="directions">

        <div class="wrap">

            <div class="section__head">
                <span class="eyebrow">
                    <@spring.message "home.directions.eyebrow"/>
                </span>
                <h2 class="h2">
                    <@spring.message "home.directions.title"/>
                </h2>
            </div>

            <div class="grid grid--3">

                <article class="card feature">
                    <span class="feature__icon dot--blue">
                        <svg width="28" height="28" viewBox="0 0 24 24"
                             fill="none" stroke="currentColor"
                             stroke-width="2"
                             stroke-linecap="round"
                             stroke-linejoin="round"
                             aria-hidden="true">
                            <path d="M3 12a9 9 0 1 0 3-6.7"/>
                            <path d="M3 4v5h5"/>
                        </svg>
                    </span>

                    <h3><@spring.message "home.directions.recovery.title"/></h3>
                    <p><@spring.message "home.directions.recovery.description"/></p>
                </article>

                <article class="card feature">
                    <span class="feature__icon dot--mint">
                        <svg width="28" height="28" viewBox="0 0 24 24"
                             fill="none" stroke="currentColor"
                             stroke-width="2"
                             stroke-linecap="round"
                             stroke-linejoin="round"
                             aria-hidden="true">
                            <path d="M5 20c0-8 6-14 15-15-1 9-7 15-15 15z"/>
                            <path d="M5 20l7-7"/>
                        </svg>
                    </span>

                    <h3><@spring.message "home.directions.wellness.title"/></h3>
                    <p><@spring.message "home.directions.wellness.description"/></p>
                </article>

                <article class="card feature">
                    <span class="feature__icon dot--sun">
                        <svg width="28" height="28" viewBox="0 0 24 24"
                             fill="none" stroke="currentColor"
                             stroke-width="2"
                             stroke-linecap="round"
                             stroke-linejoin="round"
                             aria-hidden="true">
                            <path d="M4 18l6-6 4 4 6-8"/>
                            <path d="M14 8h6v6"/>
                        </svg>
                    </span>

                    <h3><@spring.message "home.directions.development.title"/></h3>
                    <p><@spring.message "home.directions.development.description"/></p>
                </article>

            </div>

        </div>
    </section>


    <section class="section" id="programs">

        <div class="wrap">

            <div class="section__head section__head--row">

                <div>
                    <span class="eyebrow">
                        <@spring.message "home.programs.eyebrow"/>
                    </span>
                    <h2 class="h2">
                        <@spring.message "home.programs.title"/>
                    </h2>
                </div>

                <span class="muted">
                    <@spring.message "home.programs.hint"/>
                </span>

            </div>

            <div class="grid grid--2">

                <div class="course-card course-card--blue">

                    <span class="tags">
                        <span class="tag">
                            <@spring.message "home.programs.course1.label"/>
                        </span>
                        <span class="tag">
                            <@spring.message "home.programs.modules"/>
                        </span>
                        <span class="tag">
                            <@spring.message "home.programs.curator"/>
                        </span>
                    </span>

                    <div>
                        <span class="course-card__title">
                            <@spring.message "home.programs.course1.title"/>
                        </span>
                        <span class="course-card__text">
                            <@spring.message "home.programs.course1.description"/>
                        </span>
                    </div>

                    <div class="course-card__foot">

                        <span class="course-card__price">
                            <@spring.message "home.programs.price"/>
                        </span>

                        <a href="/courses"
                           class="btn btn--primary course-card__btn">

                            <@spring.message "home.programs.details"/>

                            <span class="round-arrow">
                                <svg width="18" height="18"
                                     viewBox="0 0 24 24"
                                     fill="none"
                                     stroke="currentColor"
                                     stroke-width="2.4"
                                     stroke-linecap="round"
                                     stroke-linejoin="round"
                                     aria-hidden="true">
                                    <path d="M7 17L17 7M9 7h8v8"/>
                                </svg>
                            </span>
                        </a>

                    </div>

                </div>


                <div class="course-card course-card--mint">

                    <span class="tags">
                        <span class="tag">
                            <@spring.message "home.programs.course2.label"/>
                        </span>
                        <span class="tag">
                            <@spring.message "home.programs.modules"/>
                        </span>
                        <span class="tag">
                            <@spring.message "home.programs.curator"/>
                        </span>
                    </span>

                    <div>
                        <span class="course-card__title">
                            <@spring.message "home.programs.course2.title"/>
                        </span>
                        <span class="course-card__text">
                            <@spring.message "home.programs.course2.description"/>
                        </span>
                    </div>

                    <div class="course-card__foot">

                        <span class="course-card__price">
                            <@spring.message "home.programs.price"/>
                        </span>

                        <a href="/courses"
                           class="btn btn--primary course-card__btn">

                            <@spring.message "home.programs.details"/>

                            <span class="round-arrow">
                                <svg width="18" height="18"
                                     viewBox="0 0 24 24"
                                     fill="none"
                                     stroke="currentColor"
                                     stroke-width="2.4"
                                     stroke-linecap="round"
                                     stroke-linejoin="round"
                                     aria-hidden="true">
                                    <path d="M7 17L17 7M9 7h8v8"/>
                                </svg>
                            </span>
                        </a>

                    </div>

                </div>

            </div>

        </div>
    </section>


    <section class="section section--soft" id="method">

        <div class="wrap">

            <div class="section__head">

                <span class="eyebrow">
                    <@spring.message "home.method.eyebrow"/>
                </span>

                <h2 class="h2">
                    Brain Ecology Learning System
                </h2>

                <p class="lead">
                    <@spring.message "home.method.description"/>
                </p>

            </div>

            <ol class="steps">

                <li class="step">
                    <span class="step__num">1</span>
                    <b><@spring.message "home.method.step1.title"/></b>
                    <span><@spring.message "home.method.step1.description"/></span>
                </li>

                <li class="step">
                    <span class="step__num">2</span>
                    <b><@spring.message "home.method.step2.title"/></b>
                    <span><@spring.message "home.method.step2.description"/></span>
                </li>

                <li class="step">
                    <span class="step__num">3</span>
                    <b><@spring.message "home.method.step3.title"/></b>
                    <span><@spring.message "home.method.step3.description"/></span>
                </li>

                <li class="step">
                    <span class="step__num">4</span>
                    <b><@spring.message "home.method.step4.title"/></b>
                    <span><@spring.message "home.method.step4.description"/></span>
                </li>

                <li class="step step--dark">
                    <span class="step__num">5</span>
                    <b><@spring.message "home.method.step5.title"/></b>
                    <span><@spring.message "home.method.step5.description"/></span>
                </li>

            </ol>

        </div>
    </section>


    <section class="section" id="expert">

        <div class="wrap expert">

            <div class="expert__photo">

                <img src="/images/expert-placeholder.svg"
                     alt="<@spring.message 'home.expert.photoAlt'/>">

                <div class="expert__caption">

                    <b><@spring.message "home.expert.name"/></b>

                    <span>
                        <@spring.message "home.expert.founder"/>
                    </span>

                </div>

            </div>

            <div class="expert__info">

                <span class="eyebrow">
                    <@spring.message "home.expert.eyebrow"/>
                </span>

                <h2 class="h2">
                    <@spring.message "home.expert.title"/>
                </h2>

                <p class="lead">
                    <@spring.message "home.expert.description"/>
                </p>

                <div class="grid grid--3">

                    <div class="tile">
                        <b class="big">
                            <@spring.message "home.expert.years"/>
                        </b>
                        <span>
                            <@spring.message "home.expert.practice"/>
                        </span>
                    </div>

                    <div class="tile">
                        <b class="big">[N]</b>
                        <span>
                            <@spring.message "home.expert.students"/>
                        </span>
                    </div>

                    <div class="tile">
                        <b class="big">[N]</b>
                        <span>
                            <@spring.message "home.expert.publications"/>
                        </span>
                    </div>

                </div>

                <a href="/expert" class="btn btn--primary">
                    <@spring.message "home.expert.details"/>
                </a>

            </div>

        </div>
    </section>


    <section class="section section--soft" id="results">

        <div class="wrap">

            <div class="section__head">

                <span class="eyebrow">
                    <@spring.message "home.results.eyebrow"/>
                </span>

                <h2 class="h2">
                    <@spring.message "home.results.title"/>
                </h2>

            </div>

            <div class="grid grid--3">

                <div class="result result--blue">
                    <@spring.message "home.results.result1"/>
                </div>

                <div class="result result--mint">
                    <@spring.message "home.results.result2"/>
                </div>

                <div class="result result--sun">
                    <@spring.message "home.results.result3"/>
                </div>

            </div>

            <p class="note">
                <@spring.message "home.results.disclaimer"/>
            </p>

        </div>
    </section>


    <link rel="stylesheet" href="/css/corporate.css">

    <section class="section" id="corporate">

        <div class="wrap">

            <div class="corp">

                <div class="corp__text">

                    <span class="eyebrow eyebrow--light">
                        <@spring.message "home.corporate.eyebrow"/>
                    </span>

                    <h2 class="h2">
                        <@spring.message "home.corporate.title"/>
                    </h2>

                    <p>
                        <@spring.message "home.corporate.description"/>
                    </p>

                </div>

                <div class="corp__list">

                    <span>
                        <@spring.message "home.corporate.feature1"/>
                    </span>

                    <span>
                        <@spring.message "home.corporate.feature2"/>
                    </span>

                    <span>
                        <@spring.message "home.corporate.feature3"/>
                    </span>

                </div>

                <div class="corp-form-wrap">

                    <h3 class="corp-form__title">
                        <@spring.message "home.corporate.form.title"/>
                    </h3>

                    <#if corporateSent?? && corporateSent>
                        <div class="alert alert--success">
                            <@spring.message "home.corporate.form.success"/>
                        </div>
                    </#if>

                    <form class="corp-form"
                          method="post"
                          action="/corporate-request#corporate">

                        <#if _csrf??>
                            <input type="hidden"
                                   name="${_csrf.parameterName}"
                                   value="${_csrf.token}"/>
                        </#if>

                        <label class="field">
                            <@spring.message "home.corporate.form.company"/>
                            <input class="input"
                                   type="text"
                                   name="companyName"
                                   maxlength="255"
                                   value="${(corporateRequestForm.companyName)!''}">
                            <@spring.bind "corporateRequestForm.companyName"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            <@spring.message "home.corporate.form.contact"/>
                            <input class="input"
                                   type="text"
                                   name="contactName"
                                   maxlength="100"
                                   value="${(corporateRequestForm.contactName)!''}">
                            <@spring.bind "corporateRequestForm.contactName"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            Email
                            <input class="input"
                                   type="email"
                                   name="email"
                                   maxlength="100"
                                   value="${(corporateRequestForm.email)!''}"
                                   placeholder="hr@company.kg">
                            <@spring.bind "corporateRequestForm.email"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            <@spring.message "home.corporate.form.phone"/>
                            <input class="input"
                                   type="tel"
                                   name="phone"
                                   maxlength="30"
                                   value="${(corporateRequestForm.phone)!''}"
                                   placeholder="+996 555 123 456">
                            <@spring.bind "corporateRequestForm.phone"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            <@spring.message "home.corporate.form.employees"/>
                            <input class="input"
                                   type="number"
                                   name="employeesCount"
                                   min="1"
                                   value="<#if corporateRequestForm.employeesCount??>${corporateRequestForm.employeesCount?c}</#if>">
                            <@spring.bind "corporateRequestForm.employeesCount"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <label class="field">
                            <@spring.message "home.corporate.form.course"/>
                            <select class="input" name="courseId">
                                <option value=""><@spring.message "home.corporate.form.courseAny"/></option>
                                <#list corporateCourses as course>
                                    <option value="${course.id?c}"
                                            <#if corporateRequestForm.courseId?? && corporateRequestForm.courseId == course.id>selected</#if>>
                                        ${course.title}
                                    </option>
                                </#list>
                            </select>
                        </label>

                        <label class="field corp-form__full">
                            <@spring.message "home.corporate.form.message"/>
                            <textarea class="input"
                                      name="message"
                                      maxlength="1000"
                                      rows="4">${(corporateRequestForm.message)!''}</textarea>
                            <@spring.bind "corporateRequestForm.message"/>
                            <#list spring.status.errorMessages as error>
                                <span class="field-error">${error}</span>
                            </#list>
                        </label>

                        <div class="corp-form__trap" aria-hidden="true">
                            <label>
                                Website
                                <input type="text"
                                       name="honeypot"
                                       tabindex="-1"
                                       autocomplete="off"
                                       value="">
                            </label>
                        </div>

                        <button type="submit"
                                class="btn btn--primary corp-form__full">
                            <@spring.message "home.corporate.button"/>
                        </button>

                    </form>

                </div>

            </div>

        </div>
    </section>


</@l.main>