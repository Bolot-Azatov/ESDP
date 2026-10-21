<#import "layout.ftlh" as l>

<@l.main title="Все курсы">
    <section class="section">
        <div class="wrap">
            <h1 class="h2">Все курсы</h1>

            <#if courses?has_content>
                <ul>
                    <#list courses as course>
                        <li>${course.title}</li>
                    </#list>
                </ul>
            <#else>
                <p>Курсы скоро появятся</p>
            </#if>
        </div>
    </section>
</@l.main>