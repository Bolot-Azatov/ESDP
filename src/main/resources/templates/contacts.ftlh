<#import "/spring.ftl" as spring>
<#import "macros/captcha.ftlh" as cap>
<#import "layout.ftlh" as l>
<#import "macros/i18n.ftlh" as i>

<#macro field path id label type="text" col="col-md-6">
    <@spring.bind path/>
    <#assign hasError = spring.status.errorMessages?has_content>
    <div class="${col}">
        <div class="form-floating">
            <input type="${type}"
                   class="form-control<#if hasError> is-invalid</#if>"
                   id="${id}"
                   name="${spring.status.expression}"
                   placeholder="x"
                   maxlength="100"
                   value="${spring.status.value!''}">
            <label for="${id}">${label}</label>
            <#if hasError>
                <div class="invalid-feedback">
                    <#list spring.status.errorMessages as error>${error}<#sep><br></#list>
                </div>
            </#if>
        </div>
    </div>
</#macro>

<#assign contactItems = [
{"icon":"bi-building", "label":i.t("contacts.info.company"), "value":i.t("contacts.info.companyPlaceholder")},
{"icon":"bi-card-text", "label":i.t("contacts.info.inn"), "value":i.t("contacts.info.innPlaceholder")},
{"icon":"bi-telephone", "label":i.t("contacts.info.phone"), "value":i.t("contacts.info.phonePlaceholder")},
{"icon":"bi-envelope", "label":"Email:", "value":i.t("contacts.info.emailValue")},
{"icon":"bi-geo-alt", "label":i.t("contacts.info.address"), "value":i.t("contacts.info.addressPlaceholder")},
{"icon":"bi-clock", "label":i.t("contacts.info.hours"), "value":i.t("contacts.info.hoursPlaceholder")}
]>

<@l.main title=i.t("contacts.page.title") redesign=true pages=true>

    <header class="page-head">
        <div class="container">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/">${i.t("nav.home")}</a></li>
                    <li class="breadcrumb-item active" aria-current="page">${i.t("contacts.page.title")}</li>
                </ol>
            </nav>
            <h1>${i.t("contacts.page.title")}</h1>
            <p class="page-head__lead">${i.t("contacts.page.lead")}</p>
        </div>
    </header>

    <section class="section">
        <div class="container">
            <div class="row g-4 g-lg-5">
                <div class="col-lg-5">
                    <h2 class="section-title">${i.t("contacts.info.title")}</h2>
                    <div class="d-grid gap-2 mt-4">
                        <#list contactItems as item>
                            <#if item.value?has_content>
                                <div class="contact-card" data-reveal style="--d:${((item?index + 1) * 0.05)?c}s">
                                    <div class="icon-badge"><i class="bi ${item.icon}"></i></div>
                                    <div>
                                        <small>${item.label}</small>
                                        <b<#if item.value?starts_with("[")> class="placeholder-text"</#if>>${item.value}</b>
                                    </div>
                                    <#if item.icon != "bi-clock" && !item.value?starts_with("[")>
                                        <button type="button" class="copy-btn btn btn-sm btn-outline-primary"
                                                data-contact-copy data-copy-text="${item.value}"
                                                data-copy-label="${i.t('contacts.info.copy')}"
                                                data-copied-label="${i.t('contacts.info.copied')}"
                                                aria-label="${i.t('contacts.info.copy')}"
                                                title="${i.t('contacts.info.copy')}">
                                            <i class="bi bi-copy" aria-hidden="true"></i>
                                        </button>
                                    </#if>
                                </div>
                            </#if>
                        </#list>
                    </div>
                </div>

                <div class="col-lg-7" data-reveal="right">
                    <form class="panel" method="post" action="/contacts" novalidate>
                        <#if _csrf??>
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                        </#if>

                        <div style="display: none;" aria-hidden="true">
                            <input type="text"
                                   name="honeypot"
                                   value=""
                                   tabindex="-1"
                                   autocomplete="off">
                        </div>

                        <h2 class="h4 mb-1">${i.t("contacts.form.title")}</h2>
                        <p class="text-secondary mb-3">${i.t("contacts.form.emailNotice")}</p>

                        <#if rateLimitMinutes??>
                            <div class="be-alert be-alert--error mb-3" role="alert">
                                <i class="bi bi-exclamation-circle"></i>
                                <span>
            ${springMacroRequestContext.getMessage(
            "auth.rateLimit.exceeded",
            [rateLimitMinutes?c]
            )}
        </span>
                            </div>
                        </#if>

                        <#if feedbackSent?? && feedbackSent>
                            <div class="be-alert be-alert--success mb-3">
                                <i class="bi bi-check-circle"></i>
                                <span>${i.t("contacts.form.success")}</span>
                            </div>
                        </#if>

                        <div class="row g-3">
                            <@field path="feedbackForm.name" id="name" label=i.t("contacts.form.name")/>
                            <@field path="feedbackForm.email" id="email" label="Email" type="email"/>

                            <@spring.bind "feedbackForm.message"/>
                            <div class="col-12">
                                <div class="form-floating">
                                    <textarea class="form-control<#if spring.status.errorMessages?has_content> is-invalid</#if>"
                                              id="message" name="message" placeholder="x" style="height:180px"
                                              maxlength="5000">${spring.status.value!''}</textarea>
                                    <label for="message">${i.t("contacts.form.message")}</label>
                                    <#if spring.status.errorMessages?has_content>
                                        <div class="invalid-feedback">
                                            <#list spring.status.errorMessages as error>${error}<#sep><br></#list>
                                        </div>
                                    </#if>
                                </div>
                            </div>

                            <div class="col-12">
                                <@cap.widget alertClass="alert alert-danger"/>
                                <button type="submit" class="btn btn-primary btn-lg">${i.t("contacts.form.submit")} <i class="bi bi-send ms-1"></i></button>
                            </div>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </section>

</@l.main>
