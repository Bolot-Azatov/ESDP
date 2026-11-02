<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "auth.forgotSent.title"/></#assign>

<@l.auth title=pageTitle tab="">

    <div class="tab-panel">

        <h2>
            <@spring.message "auth.forgotSent.title"/>
        </h2>

        <div class="alert alert--success">
            <@spring.message "auth.forgotSent.description"/>
        </div>

        <a href="/login" class="back-link">
            <@spring.message "auth.forgot.back"/>
        </a>

    </div>

</@l.auth>
