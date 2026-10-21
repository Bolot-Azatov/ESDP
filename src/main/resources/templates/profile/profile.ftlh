<#import "/spring.ftl" as spring>
<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title="Профиль" active="profile">
    <div>
        <p><strong>Имя:</strong> ${profileUser.firstName}</p>
        <p><strong>Фамилия:</strong> ${profileUser.lastName}</p>
        <p><strong>Email:</strong> ${profileUser.email}</p>

        <p><strong>Телефон:</strong>
            <#if profileUser.phone?has_content>
                ${profileUser.phone}
            <#else>
                не указан
            </#if>
        </p>
    </div>

    <hr>

    <h3>Редактирование профиля</h3>

    <#if profileSaved?? && profileSaved>
        <p style="color: green;">Профиль обновлён</p>
    </#if>

    <form method="post" action="/cabinet/profile">

        <input type="hidden"
               name="${_csrf.parameterName}"
               value="${_csrf.token}">

        <div>
            <label for="name">Имя</label>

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
            <label for="lastName">Фамилия</label>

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
            <label for="phone">Телефон</label>

            <@spring.bind "profileForm.phone"/>
            <input type="text"
                   id="phone"
                   name="phone"
                   value="${spring.status.value!''}">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <button type="submit" class="btn btn--primary">Сохранить</button>
    </form>


    <hr>

    <h3>Смена пароля</h3>

    <#if passwordChanged?? && passwordChanged>
        <p style="color: green;">Пароль изменён</p>
    </#if>

    <form method="post" action="/cabinet/profile/password">

        <input type="hidden"
               name="${_csrf.parameterName}"
               value="${_csrf.token}">

        <div>
            <label for="oldPassword">Текущий пароль</label>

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
            <label for="newPassword">Новый пароль</label>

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
            <label for="confirmPassword">Повторите новый пароль</label>

            <@spring.bind "changePasswordForm.confirmPassword"/>

            <input type="password"
                   id="confirmPassword"
                   name="confirmPassword"
                   autocomplete="new-password">

            <#list spring.status.errorMessages as error>
                <p style="color: red;">${error}</p>
            </#list>
        </div>

        <button type="submit" class="btn btn--primary">Сменить пароль</button>

    </form>

</@c.cabinet>