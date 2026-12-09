<#import "/spring.ftl" as spring>
<#import "captcha.ftlh" as cap>

<#macro field name label type="text" maxlength="" placeholder=" " min="">
    <@spring.bind "corporateRequestForm." + name/>
    <#local invalid = spring.status.error>
    <#local value = spring.status.value!"">
    <div class="form-floating">
        <input class="form-control<#if invalid> is-invalid</#if>" id="corp-${name}" name="${name}" type="${type}"
               placeholder="${placeholder}"<#if maxlength?has_content> maxlength="${maxlength}"</#if><#if min?has_content> min="${min}"</#if>
               value="<#if value?is_number>${value?c}<#else>${value}</#if>">
        <label for="corp-${name}">${label}</label>
        <#if invalid>
            <div class="invalid-feedback">${spring.status.errorMessages?first}</div>
        </#if>
    </div>
</#macro>

<#macro form courses=[]>
    <form class="corp__form" method="post" action="/corporate-request#corporate" novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <h3 class="h4 mb-4"><@spring.message "home.corporate.form.title"/></h3>

        <#if rateLimitMinutes??>
            <div class="alert alert-danger" role="alert">
                ${springMacroRequestContext.getMessage(
                "auth.rateLimit.exceeded",
                [rateLimitMinutes?c]
                )}
            </div>
        </#if>

        <#if corporateSent?? && corporateSent>
            <div class="be-alert be-alert--success mb-4" role="status">
                <i class="bi bi-check-circle"></i>
                <@spring.message "home.corporate.form.success"/>
            </div>
        </#if>

        <#local companyLabel><@spring.message "home.corporate.form.company"/></#local>
        <#local contactLabel><@spring.message "home.corporate.form.contact"/></#local>
        <#local phoneLabel><@spring.message "home.corporate.form.phone"/></#local>
        <#local employeesLabel><@spring.message "home.corporate.form.employees"/></#local>

        <div class="row g-3">
            <div class="col-md-6"><@field name="companyName" label=companyLabel maxlength="255"/></div>
            <div class="col-md-6"><@field name="contactName" label=contactLabel maxlength="100"/></div>
            <div class="col-md-6"><@field name="email" label="Email" type="email" maxlength="100" placeholder="hr@company.kg"/></div>
            <div class="col-md-6"><@field name="phone" label=phoneLabel type="tel" maxlength="30" placeholder="+996 555 123 456"/></div>
            <div class="col-md-6"><@field name="employeesCount" label=employeesLabel type="number" min="1"/></div>
            <div class="col-md-6">
                <div class="form-floating">
                    <select class="form-select" id="corp-courseId" name="courseId">
                        <option value=""><@spring.message "home.corporate.form.courseAny"/></option>
                        <#list courses as course>
                            <option value="${course.id?c}"<#if (corporateRequestForm.courseId)?? && corporateRequestForm.courseId == course.id> selected</#if>>${course.title}</option>
                        </#list>
                    </select>
                    <label for="corp-courseId"><@spring.message "home.corporate.form.course"/></label>
                </div>
            </div>
            <div class="col-12">
                <@spring.bind "corporateRequestForm.message"/>
                <div class="form-floating">
                    <textarea class="form-control<#if spring.status.error> is-invalid</#if>" id="corp-message" name="message"
                              placeholder=" " style="height: 110px" maxlength="1000">${spring.status.value!''}</textarea>
                    <label for="corp-message"><@spring.message "home.corporate.form.message"/></label>
                    <#if spring.status.error>
                        <div class="invalid-feedback">${spring.status.errorMessages?first}</div>
                    </#if>
                </div>
            </div>
            <div class="corp__trap" aria-hidden="true">
                <input type="text" name="honeypot" tabindex="-1" autocomplete="off" value="">
            </div>
            <div class="col-12">
                <@cap.widget alertClass="alert alert-danger"/>
                <button type="submit" class="btn btn-primary btn-lg w-100">
                    <@spring.message "home.corporate.button"/> <i class="bi bi-send ms-1"></i>
                </button>
            </div>
        </div>
    </form>
</#macro>
