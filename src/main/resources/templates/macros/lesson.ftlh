<#import "cabinet.ftlh" as c>

<#macro lessonNav structure currentItem completedIds tx doneModules=[]>
    <nav aria-label="${c.t('lesson.program')}">
        <#list structure.modules as m>
            <#assign isModCurrent = m.items?filter(i -> i.id == currentItem.id)?has_content>
            <#assign isModDone = doneModules?seq_contains(m.number)>

            <div class="toc-module<#if isModDone> is-done</#if><#if isModCurrent> is-current</#if>">
                <button type="button" data-bs-toggle="collapse" data-bs-target="#tm${m.number}"
                        aria-expanded="${isModCurrent?c}" aria-controls="tm${m.number}">
                    <span class="toc-module__num"><#if isModDone><i class="bi bi-check-lg"></i><#else>${m.number}</#if></span>
                    <span>${tx.module(m.module).title}</span>
                    <i class="bi bi-chevron-down"></i>
                </button>
                <div class="collapse<#if isModCurrent> show</#if>" id="tm${m.number}">
                    <ul class="toc-items">
                        <#list m.items as i>
                            <li>
                                <a href="/learn/${structure.course.id?c}/lessons/${i.id?c}"
                                   class="<#if completedIds?seq_contains(i.id)>is-done</#if><#if i.id == currentItem.id> is-current</#if>"<#if i.id == currentItem.id> aria-current="page"</#if>>
                                    ${tx.item(i).title}
                                </a>
                            </li>
                        </#list>
                    </ul>
                </div>
            </div>
        </#list>
    </nav>
</#macro>