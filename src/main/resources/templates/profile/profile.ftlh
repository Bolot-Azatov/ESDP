<#import "/spring.ftl" as spring>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/telegram.ftlh" as tg>

<#macro field path id label type="text" showValue=true autocomplete="" col="col-12">
    <@spring.bind path/>
    <#assign hasError = spring.status.errorMessages?has_content>
    <div class="${col}">
        <div class="form-floating<#if type == "password"> pw-field</#if>">
            <input type="${type}"
                   class="form-control<#if hasError> is-invalid</#if>"
                   id="${id}"
                   name="${spring.status.expression}"
                   placeholder="x"
                   <#if showValue>value="${spring.status.value!''}"</#if>
                   <#if autocomplete?has_content>autocomplete="${autocomplete}"</#if>>
            <label for="${id}">${label}</label>
            <#if type == "password">
                <button type="button" class="pw-toggle" aria-label="${label}" data-pw-toggle="${id}"><i class="bi bi-eye"></i></button>
            </#if>
            <#if hasError>
                <div class="invalid-feedback">
                    <#list spring.status.errorMessages as error>${error}<#sep><br></#list>
                </div>
            </#if>
        </div>
    </div>
</#macro>

<#assign firstInitial = (profileUser.firstName?has_content)?then(profileUser.firstName?substring(0, 1)?upper_case, "")>
<#assign lastInitial = (profileUser.lastName?has_content)?then(profileUser.lastName?substring(0, 1)?upper_case, "")>

<@c.cabinet title=c.t("cabinet.profile.title") active="profile" redesign=true>

    <section class="panel mb-3">
        <div class="profile-head">
            <span class="avatar avatar--lg avatar--dark">${firstInitial}${lastInitial}</span>
            <div>
                <h2 class="h3 mb-0">${profileUser.firstName} ${profileUser.lastName}</h2>
                <span class="text-secondary">${profileUser.email}</span>
            </div>
        </div>
        <div class="info-list">
            <div><small>${c.t("cabinet.profile.name")}</small><b>${profileUser.firstName}</b></div>
            <div><small>${c.t("cabinet.profile.lastName")}</small><b>${profileUser.lastName}</b></div>
            <div><small>${c.t("cabinet.profile.email")}</small><b>${profileUser.email}</b></div>
            <div><small>${c.t("cabinet.profile.phone")}</small><b><#if profileUser.phone?has_content>${profileUser.phone}<#else>${c.t("cabinet.profile.noPhone")}</#if></b></div>
        </div>
    </section>

    <#if telegramEnabled!false>
        <@tg.panel linked=(profileUser.telegramChatId??) />
    </#if>

    <div class="row g-3">
        <div class="col-xl-6">
            <form class="panel h-100" method="post" action="/cabinet/profile" novalidate>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <h2 class="panel__title">${c.t("cabinet.profile.edit")}</h2>

                <#if profileSaved?? && profileSaved>
                    <div class="be-alert be-alert--success mb-3"><i class="bi bi-check-circle"></i><span>${c.t("cabinet.profile.saved")}</span></div>
                </#if>

                <div class="row g-3">
                    <@field path="profileForm.name" id="name" label=c.t("cabinet.profile.name") col="col-sm-6"/>
                    <@field path="profileForm.lastName" id="lastName" label=c.t("cabinet.profile.lastName") col="col-sm-6"/>
                    <div class="col-12">
                        <div class="form-floating">
                            <input type="email" class="form-control" id="profileEmail" value="${profileUser.email}" placeholder="x" disabled readonly>
                            <label for="profileEmail">${c.t("cabinet.profile.email")}</label>
                        </div>
                        <div class="form-text">${c.t("cabinet.profile.emailReadonly")}</div>
                    </div>
                    <@field path="profileForm.phone" id="phone" label=c.t("cabinet.profile.phone") type="tel"/>
                </div>

                <button type="submit" class="btn btn-primary mt-3">${c.t("cabinet.profile.save")}</button>
            </form>
        </div>

        <div class="col-xl-6">
            <form class="panel h-100" method="post" action="/cabinet/profile/password" novalidate>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
                <h2 class="panel__title">${c.t("cabinet.profile.passwordTitle")}</h2>

                <#if passwordChanged?? && passwordChanged>
                    <div class="be-alert be-alert--success mb-3"><i class="bi bi-shield-check"></i><span>${c.t("cabinet.profile.passwordChanged")}</span></div>
                </#if>

                <div class="row g-3">
                    <@field path="changePasswordForm.oldPassword" id="oldPassword" label=c.t("cabinet.profile.oldPassword") type="password" showValue=false autocomplete="current-password"/>
                    <@field path="changePasswordForm.newPassword" id="newPassword" label=c.t("cabinet.profile.newPassword") type="password" showValue=false autocomplete="new-password"/>
                    <@field path="changePasswordForm.confirmPassword" id="confirmPassword" label=c.t("cabinet.profile.confirmPassword") type="password" showValue=false autocomplete="new-password"/>
                </div>

                <button type="submit" class="btn btn-primary mt-3">${c.t("cabinet.profile.changePassword")}</button>
            </form>
        </div>
    </div>

</@c.cabinet>
