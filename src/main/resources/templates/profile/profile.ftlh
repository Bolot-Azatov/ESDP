<#import "/spring.ftl" as spring>
<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.profile.title") active="profile">
    <div>
        <p><strong>${c.t("cabinet.profile.name")}:</strong> ${profileUser.firstName}</p>
        <p><strong>${c.t("cabinet.profile.lastName")}:</strong> ${profileUser.lastName}</p>
        <p><strong>${c.t("cabinet.profile.email")}:</strong> ${profileUser.email}</p>

        <p><strong>${c.t("cabinet.profile.phone")}:</strong>
            <#if profileUser.phone?has_content>
                ${profileUser.phone}
            <#else>
                ${c.t("cabinet.profile.noPhone")}
            </#if>
        </p>
    </div>

    <hr>

    <h3>${c.t("cabinet.profile.edit")}</h3>

    <#if profileSaved?? && profileSaved>
        <p style="color: green;">${c.t("cabinet.profile.saved")}</p>
    </#if>

    <form method="post" action="/cabinet/profile">

        <input type="hidden"
               name="${_csrf.parameterName}"
               value="${_csrf.token}">

        <div>
            <label for="name">${c.t("cabinet.profile.name")}</label>

            <@spring.bind "profileForm.name"/>
            <input type="text"
                   id="name"
                   name="name"
                   value="${spring.status.value}">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <div>
            <label for="lastName">${c.t("cabinet.profile.lastName")}</label>

            <@spring.bind "profileForm.lastName"/>
            <input type="text"
                   id="lastName"
                   name="lastName"
                   value="${spring.status.value}">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <div>
            <label for="phone">${c.t("cabinet.profile.phone")}</label>

            <@spring.bind "profileForm.phone"/>
            <input type="text"
                   id="phone"
                   name="phone"
                   value="${spring.status.value!''}">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <button type="submit" class="btn btn--primary">${c.t("cabinet.profile.save")}</button>
    </form>


    <hr>

    <h3>${c.t("cabinet.profile.passwordTitle")}</h3>

    <#if passwordChanged?? && passwordChanged>
        <p style="color: green;">${c.t("cabinet.profile.passwordChanged")}</p>
    </#if>

    <form method="post" action="/cabinet/profile/password">

        <input type="hidden"
               name="${_csrf.parameterName}"
               value="${_csrf.token}">

        <div>
            <label for="oldPassword">${c.t("cabinet.profile.oldPassword")}</label>

            <@spring.bind "changePasswordForm.oldPassword"/>

            <input type="password"
                   id="oldPassword"
                   name="oldPassword"
                   autocomplete="current-password">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <div>
            <label for="newPassword">${c.t("cabinet.profile.newPassword")}</label>

            <@spring.bind "changePasswordForm.newPassword"/>

            <input type="password"
                   id="newPassword"
                   name="newPassword"
                   autocomplete="new-password">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <div>
            <label for="confirmPassword">${c.t("cabinet.profile.confirmPassword")}</label>

            <@spring.bind "changePasswordForm.confirmPassword"/>

            <input type="password"
                   id="confirmPassword"
                   name="confirmPassword"
                   autocomplete="new-password">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <button type="submit" class="btn btn--primary">${c.t("cabinet.profile.changePassword")}</button>

    </form>

</@c.cabinet>