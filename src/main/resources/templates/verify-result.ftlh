
<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.verifyResult.title"/></#assign>

<@l.auth title=pageTitle tab="">

    <div class="tab-panel">

        <#if verified>

            <h2>
                <#if alreadyVerified>
                    <@spring.message "auth.verifyResult.alreadyTitle"/>
                <#else>
                    <@spring.message "auth.verifyResult.successTitle"/>
                </#if>
            </h2>

            <div class="alert alert--success">
                <#if alreadyVerified>
                    <@spring.message "auth.verifyResult.already"/>
                <#else>
                    <@spring.message "auth.verifyResult.success"/>
                </#if>
            </div>

            <a href="/login"
               class="btn btn--primary btn--block">

                <@spring.message "auth.login.submit"/>

            </a>

        <#else>

            <h2>
                <@spring.message "auth.verifyResult.invalidTitle"/>
            </h2>

            <div class="alert alert--error">
                <@spring.message "auth.verifyResult.invalid"/>
            </div>

            <a href="/login"
               class="btn btn--primary btn--block">

                <@spring.message "auth.login.submit"/>

            </a>

        </#if>

    </div>

</@l.auth>
