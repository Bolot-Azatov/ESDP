
<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.resetInvalid.title"/></#assign>

<@l.auth title=pageTitle tab="">

    <div class="tab-panel">

        <h2>
            <@spring.message "auth.resetInvalid.title"/>
        </h2>

        <div class="alert alert--error">
            <@spring.message "auth.resetInvalid.description"/>
        </div>

        <a href="/forgot-password"
           class="btn btn--primary btn--block">

            <@spring.message "auth.resetInvalid.retry"/>

        </a>

    </div>

</@l.auth>
