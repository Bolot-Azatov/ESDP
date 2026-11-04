<#import "cabinet.ftlh" as c>

<#macro lessonNav structure currentItem completedIds tx>
    <nav class="toc" aria-label="${c.t('lesson.program')}">
        <#list structure.modules as m>
            <#assign isModCurrent = m.items?filter(i -> i.id == currentItem.id)?has_content>
            <#assign mandatoryItems = m.items?filter(i -> i.isMandatory)>
            <#assign isModDone = mandatoryItems?has_content && mandatoryItems?filter(i -> !completedIds?seq_contains(i.id))?size == 0>

            <div class="toc__group">
                <a class="toc__mod <#if isModCurrent>is-current</#if> <#if isModDone>is-done</#if>" href="#">
                    <span class="toc__num"><#if isModDone>✓<#else>${m.number}</#if></span>
                    <span class="toc__mod-title">${tx.module(m.module).title}</span>
                </a>

                <ul class="toc__lessons">
                    <#list m.items as i>
                        <#assign isLessonDone = completedIds?seq_contains(i.id)>
                        <#assign isLessonCurrent = (i.id == currentItem.id)>

                        <li>
                            <a class="toc__lesson <#if isLessonDone>is-done</#if> <#if isLessonCurrent>is-current</#if>"
                               href="/learn/${structure.course.id?c}/lessons/${i.id?c}">
                                <span class="toc__dot" aria-hidden="true"></span>
                                <span class="toc__lesson-title">${tx.item(i).title}</span>
                            </a>
                        </li>
                    </#list>
                </ul>
            </div>
        </#list>
    </nav>
</#macro>