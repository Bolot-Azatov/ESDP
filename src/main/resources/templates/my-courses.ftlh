<#import "macros/cabinet.ftlh" as c>
<#import "macros/format.ftlh" as f>

<#assign tabs = ["all", "active", "done"]>

<@c.cabinet title=c.t("cabinet.menu.courses") active="courses" redesign=true>

    <#if courses?has_content || tab != "all">
        <nav class="nav be-pills mb-4" aria-label="${c.t("cabinet.courses.tabs")}">
            <#list tabs as t>
                <a href="/cabinet/courses?tab=${t}" class="nav-link<#if t == tab> active</#if>"<#if t == tab> aria-current="page"</#if>>${c.t("cabinet.courses.tab." + t)}</a>
            </#list>
        </nav>
    </#if>

    <#if courses?has_content>
        <div class="d-grid gap-3">
            <#list courses as item>
                <section class="panel my-course" data-reveal>
                    <div class="my-course__cover<#if item?is_even_item> my-course__cover--alt</#if>">
                        <i class="bi bi-journal-bookmark"></i>
                    </div>
                    <div>
                        <div class="d-flex flex-wrap gap-2">
                            <span class="tag"><i class="bi bi-collection"></i> ${c.t("cabinet.courses.modulesDone." + f.pluralForm(item.moduleCount), item.completedModules, item.moduleCount)}</span>
                        </div>
                        <h3>${item.title}</h3>
                        <div class="be-progress" role="progressbar" aria-valuenow="${item.percent?c}" aria-valuemin="0" aria-valuemax="100">
                            <span class="be-progress__fill" data-progress="${item.percent?c}" style="width:0"></span>
                        </div>
                        <div class="my-course__meta">
                            <span><i class="bi bi-graph-up"></i> ${c.t("cabinet.progress", item.percent)}</span>
                            <span><i class="bi bi-calendar-check"></i> ${c.t("cabinet.courses.access", item.accessEndDateText)}</span>
                        </div>
                        <div class="mt-3">
                            <#if item.lastItem??>
                                <a href="/learn/${item.course.id?c}/lessons/${item.lastItem.id?c}" class="btn btn-primary">
                                    ${c.t("cabinet.courses.open")} <i class="bi bi-arrow-right ms-1"></i>
                                </a>
                            <#else>
                                <p class="text-secondary mb-0">
                                    <i class="bi bi-hourglass-split me-1"></i> ${c.t("cabinet.materials.soon")}
                                </p>
                            </#if>
                        </div>
                    </div>
                </section>
            </#list>
        </div>
    <#elseif tab != "all">
        <p class="text-secondary">${c.t("cabinet.courses.emptyTab")}</p>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-journal-bookmark"></i></div>
            <h3 class="h4">${c.t("cabinet.courses.empty")}</h3>
            <a href="/courses" class="btn btn-primary">${c.t("cabinet.courses.browse")} <i class="bi bi-arrow-right ms-1"></i></a>
        </div>
    </#if>

</@c.cabinet>
