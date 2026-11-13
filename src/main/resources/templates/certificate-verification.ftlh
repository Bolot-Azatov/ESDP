<#import "/spring.ftl" as spring>
<#import "layout.ftlh" as l>

<#assign pageTitle><@spring.message "certificate.verify.title"/></#assign>

<@l.main title=pageTitle>
    <section class="section">
        <div class="wrap">
            <div class="card">
                <h1 class="h2">
                    <@spring.message "certificate.verify.title"/>
                </h1>

                <#if certificate??>
                    <div class="alert alert--success">
                        <@spring.message "certificate.verify.valid"/>
                    </div>

                    <p>
                        <strong><@spring.message "certificate.verify.student"/>:</strong>
                        ${certificate.studentName}
                    </p>
                    <p>
                        <strong><@spring.message "certificate.verify.course"/>:</strong>
                        ${certificate.courseTitle}
                    </p>
                    <p>
                        <strong><@spring.message "certificate.verify.date"/>:</strong>
                        ${certificate.issuedDate}
                    </p>
                <#else>
                    <div class="alert alert--error">
                        <@spring.message "certificate.verify.notFound"/>
                    </div>
                </#if>
            </div>
        </div>
    </section>
</@l.main>