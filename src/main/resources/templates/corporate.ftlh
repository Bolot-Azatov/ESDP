<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>
<#import "macros/i18n.ftlh" as i>
<#import "macros/captcha.ftlh" as cap>

<#macro field path id label type="text" col="col-md-6" maxlength="">
    <@spring.bind path/>
    <#assign hasError = spring.status.errorMessages?has_content>
    <div class="${col}">
        <div class="form-floating">
            <input type="${type}"
                   class="form-control<#if hasError> is-invalid</#if>"
                   id="${id}"
                   name="${spring.status.expression}"
                   placeholder="x"
                   <#if maxlength?has_content>maxlength="${maxlength}"</#if>
                   <#if type == "number">min="1"</#if>
                   value="<#if spring.status.value?? && spring.status.value?is_number>${spring.status.value?c}<#else>${spring.status.value!''}</#if>">
            <label for="${id}">${label}</label>
            <#if hasError>
                <div class="invalid-feedback">
                    <#list spring.status.errorMessages as error>${error}<#sep><br></#list>
                </div>
            </#if>
        </div>
    </div>
</#macro>

<#assign features = [
    {"num":"1", "icon":"bi-people"},
    {"num":"2", "icon":"bi-person-badge"},
    {"num":"3", "icon":"bi-bar-chart-line"}
]>

<#assign pageHeading = (page.title)!i.t("corporate.page.title")>

<@l.main title=pageHeading redesign=true pages=true>

    <header class="page-head">
        <div class="container">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/">${i.t("nav.home")}</a></li>
                    <li class="breadcrumb-item active" aria-current="page">${i.t("nav.business")}</li>
                </ol>
            </nav>
            <span class="eyebrow mt-3" style="color:#A9C6FF">${i.t("corporate.page.eyebrow")}</span>
            <h1>${pageHeading}</h1>
            <#if page?? && page.html?has_content>
                <div class="page-head__lead" data-zoomable>${page.html?no_esc}</div>
            <#else>
                <p class="page-head__lead">${i.t("corporate.page.lead")}</p>
            </#if>
            <div class="d-flex flex-wrap gap-2 mt-4">
                <a href="#request" class="btn btn-light btn-lg text-primary">${i.t("corporate.action.btn")} <i class="bi bi-arrow-down ms-1"></i></a>
            </div>
        </div>
    </header>

    <section class="section">
        <div class="container">
            <div class="row g-4">
                <#list features as item>
                    <div class="col-md-4" data-reveal style="--d:${(item?index * 0.08)?c}s">
                        <div class="feature-card">
                            <div class="icon-badge"><i class="bi ${item.icon}"></i></div>
                            <h3>${i.t("corporate.feature" + item.num + ".title")}</h3>
                            <p class="text-secondary mb-0">${i.t("corporate.feature" + item.num + ".desc")}</p>
                        </div>
                    </div>
                </#list>
            </div>
        </div>
    </section>

    <section class="section section--dark">
        <div class="container">
            <div class="mb-5" data-reveal>
                <span class="eyebrow">${i.t("corporate.steps.eyebrow")}</span>
                <h2 class="section-title">${i.t("corporate.steps.title")}</h2>
            </div>
            <div class="h-steps">
                <#list 1..4 as n>
                    <div class="h-step" data-reveal style="--d:${(n * 0.05)?c}s">
                        <b>${i.t("corporate.step" + n + ".title")}</b>
                        <span>${i.t("corporate.step" + n + ".desc")}</span>
                    </div>
                </#list>
            </div>
        </div>
    </section>

    <section class="section" id="request">
        <div class="container">
            <div class="row g-4 g-lg-5 align-items-start">
                <div class="col-lg-5" data-reveal="left">
                    <span class="eyebrow">${i.t("corporate.action.eyebrow")}</span>
                    <h2 class="section-title">${i.t("corporate.action.title")}</h2>
                    <p class="lead-muted">${i.t("corporate.action.desc")}</p>
                </div>
                <div class="col-lg-7" data-reveal="right">
                    <form class="panel" method="post" action="/corporate-request" novalidate>
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        </#if>
                        <input type="hidden" name="from" value="corporate">

                        <h3 class="h4 mb-3">${i.t("home.corporate.form.title")}</h3>

                        <#if rateLimitMinutes??>
                            <div class="alert alert-danger" role="alert">
                                ${springMacroRequestContext.getMessage(
                                "auth.rateLimit.exceeded",
                                [rateLimitMinutes?c]
                                )}
                            </div>
                        </#if>

                        <#if corporateSent?? && corporateSent>
                            <div class="be-alert be-alert--success mb-3">
                                <i class="bi bi-check-circle"></i>
                                <span>${i.t("home.corporate.form.success")}</span>
                            </div>
                        </#if>

                        <div class="row g-3">
                            <@field path="corporateRequestForm.companyName" id="companyName" label=i.t("home.corporate.form.company") maxlength="255"/>
                            <@field path="corporateRequestForm.contactName" id="contactName" label=i.t("home.corporate.form.contact") maxlength="100"/>
                            <@field path="corporateRequestForm.email" id="email" label="Email" type="email" maxlength="100"/>
                            <@field path="corporateRequestForm.phone" id="phone" label=i.t("home.corporate.form.phone") type="tel" maxlength="30"/>
                            <@field path="corporateRequestForm.employeesCount" id="employeesCount" label=i.t("home.corporate.form.employees") type="number"/>

                            <div class="col-md-6">
                                <div class="form-floating">
                                    <select class="form-select" id="courseId" name="courseId">
                                        <option value="">${i.t("home.corporate.form.courseAny")}</option>
                                        <#list corporateCourses as course>
                                            <option value="${course.id?c}"
                                                    <#if corporateRequestForm.courseId?? && corporateRequestForm.courseId == course.id>selected</#if>>${course.title}</option>
                                        </#list>
                                    </select>
                                    <label for="courseId">${i.t("home.corporate.form.course")}</label>
                                </div>
                            </div>

                            <@spring.bind "corporateRequestForm.message"/>
                            <div class="col-12">
                                <div class="form-floating">
                                    <textarea class="form-control<#if spring.status.errorMessages?has_content> is-invalid</#if>"
                                              id="message" name="message" placeholder="x" style="height:110px"
                                              maxlength="1000">${spring.status.value!''}</textarea>
                                    <label for="message">${i.t("home.corporate.form.message")}</label>
                                    <#if spring.status.errorMessages?has_content>
                                        <div class="invalid-feedback">
                                            <#list spring.status.errorMessages as error>${error}<#sep><br></#list>
                                        </div>
                                    </#if>
                                </div>
                            </div>

                            <div class="d-none" aria-hidden="true">
                                <input type="text" name="honeypot" tabindex="-1" autocomplete="off" value="">
                            </div>

                            <div class="col-12">
                                <@cap.widget alertClass="alert alert-danger"/>
                                <button type="submit" class="btn btn-primary btn-lg w-100">${i.t("home.corporate.button")} <i class="bi bi-send ms-1"></i></button>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </section>

</@l.main>
