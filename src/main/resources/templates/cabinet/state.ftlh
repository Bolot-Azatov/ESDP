<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<#macro trendMetric label cur prev=0.0 hasPrevious=false isInverse=false>
    <div class="trend-tile">
        <small>${label}</small>
        <b>${cur?string["0.0"]}</b>
        <#if hasPrevious>
            <#local diff = cur - prev>
            <p class="small text-secondary mb-1">${c.t("cabinet.state.previousWeek")}: ${prev?string["0.0"]}</p>
            <#if diff gt 0.05>
                <span class="trend <#if isInverse>trend--down<#else>trend--up</#if>">▲ +${diff?string["0.0"]}</span>
            <#elseif diff lt -0.05>
                <span class="trend <#if isInverse>trend--up<#else>trend--down</#if>">▼ ${diff?string["0.0"]}</span>
            <#else>
                <span class="trend trend--same">= 0.0</span>
            </#if>
        </#if>
    </div>
</#macro>

<@c.cabinet title=c.t("cabinet.state.title") active="state" redesign=true>
    <#if stateSaved?? && stateSaved>
        <div class="be-alert be-alert--success mb-3">
            <i class="bi bi-check-circle"></i>
            <span>${c.t("cabinet.state.saved")}</span>
        </div>
    </#if>

    <div class="row g-3">
        <div class="col-xl-7">
            <form class="panel h-100" method="post" action="/cabinet/state" novalidate data-single-submit>
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <span class="eyebrow mb-1">${c.t("cabinet.state.eyebrow")}</span>
                <p class="text-secondary">${c.t("cabinet.state.subtitle", scaleMin?c, scaleMax?c)}</p>

                <!-- Уровень энергии -->
                <div class="state-slider">
                    <div class="state-slider__head">
                        <label for="energyLevel"><i class="bi bi-lightning-charge"></i> ${c.t("cabinet.state.energy")}</label>
                        <output for="energyLevel" id="energyLevelOut">${(stateForm.energyLevel!scaleMiddle)?c}</output>
                    </div>
                    <@spring.bind "stateForm.energyLevel"/>
                    <input type="range" class="be-range<#if spring.status.error> is-invalid</#if>" id="energyLevel" name="energyLevel" min="${scaleMin?c}" max="${scaleMax?c}" step="1" value="${(stateForm.energyLevel!scaleMiddle)?c}" data-state-range>
                    <div class="state-slider__ends">
                        <span>${scaleMin?c} — ${c.t("cabinet.state.min")}</span>
                        <span>${scaleMax?c} — ${c.t("cabinet.state.max")}</span>
                    </div>
                    <#list spring.status.errorMessages as error>
                        <div class="invalid-feedback d-block">${error}</div>
                    </#list>
                </div>

                <!-- Ясность ума и концентрация -->
                <div class="state-slider">
                    <div class="state-slider__head">
                        <label for="mentalClarity"><i class="bi bi-lightbulb"></i> ${c.t("cabinet.state.clarity")}</label>
                        <output for="mentalClarity" id="mentalClarityOut">${(stateForm.mentalClarity!scaleMiddle)?c}</output>
                    </div>
                    <@spring.bind "stateForm.mentalClarity"/>
                    <input type="range" class="be-range<#if spring.status.error> is-invalid</#if>" id="mentalClarity" name="mentalClarity" min="${scaleMin?c}" max="${scaleMax?c}" step="1" value="${(stateForm.mentalClarity!scaleMiddle)?c}" data-state-range>
                    <div class="state-slider__ends">
                        <span>${scaleMin?c} — ${c.t("cabinet.state.min")}</span>
                        <span>${scaleMax?c} — ${c.t("cabinet.state.max")}</span>
                    </div>
                    <#list spring.status.errorMessages as error>
                        <div class="invalid-feedback d-block">${error}</div>
                    </#list>
                </div>

                <!-- Уровень стресса -->
                <div class="state-slider">
                    <div class="state-slider__head">
                        <label for="stressLevel"><i class="bi bi-activity"></i> ${c.t("cabinet.state.stress")}</label>
                        <output for="stressLevel" id="stressLevelOut">${(stateForm.stressLevel!scaleMiddle)?c}</output>
                    </div>
                    <@spring.bind "stateForm.stressLevel"/>
                    <input type="range" class="be-range be-range--stress<#if spring.status.error> is-invalid</#if>" id="stressLevel" name="stressLevel" min="${scaleMin?c}" max="${scaleMax?c}" step="1" value="${(stateForm.stressLevel!scaleMiddle)?c}" data-state-range>
                    <div class="state-slider__ends">
                        <span>${scaleMin?c} — ${c.t("cabinet.state.stressMin")}</span>
                        <span>${scaleMax?c} — ${c.t("cabinet.state.stressMax")}</span>
                    </div>
                    <#list spring.status.errorMessages as error>
                        <div class="invalid-feedback d-block">${error}</div>
                    </#list>
                </div>

                <!-- Качество сна -->
                <div class="state-slider">
                    <div class="state-slider__head">
                        <label for="sleepQuality"><i class="bi bi-moon-stars"></i> ${c.t("cabinet.state.sleep")}</label>
                        <output for="sleepQuality" id="sleepQualityOut">${(stateForm.sleepQuality!scaleMiddle)?c}</output>
                    </div>
                    <@spring.bind "stateForm.sleepQuality"/>
                    <input type="range" class="be-range<#if spring.status.error> is-invalid</#if>" id="sleepQuality" name="sleepQuality" min="${scaleMin?c}" max="${scaleMax?c}" step="1" value="${(stateForm.sleepQuality!scaleMiddle)?c}" data-state-range>
                    <div class="state-slider__ends">
                        <span>${scaleMin?c} — ${c.t("cabinet.state.min")}</span>
                        <span>${scaleMax?c} — ${c.t("cabinet.state.max")}</span>
                    </div>
                    <#list spring.status.errorMessages as error>
                        <div class="invalid-feedback d-block">${error}</div>
                    </#list>
                </div>

                <!-- Заметка о дне -->
                <div class="form-floating mt-3 mb-3">
                    <@spring.bind "stateForm.notes"/>
                    <textarea class="form-control<#if spring.status.error> is-invalid</#if>" id="notes" name="notes" maxlength="1000" placeholder="${c.t("cabinet.state.notesPlaceholder")}" style="height:90px">${(stateForm.notes)!''}</textarea>
                    <label for="notes">${c.t("cabinet.state.notes")}</label>
                    <#list spring.status.errorMessages as error>
                        <div class="invalid-feedback d-block">${error}</div>
                    </#list>
                </div>

                <button type="submit" class="btn btn-primary">
                    <#if hasToday>${c.t("cabinet.state.update")}<#else>${c.t("cabinet.state.submit")}</#if>
                </button>
            </form>
        </div>

        <!-- Динамика самооценки -->
        <div class="col-xl-5">
            <section class="panel h-100">
                <h2 class="h5 mb-1">${c.t("cabinet.state.dynamicsTitle")}</h2>
                <p class="text-secondary small">${c.t("cabinet.state.dynamicsSubtitle")}</p>
                <#if comparison.currentWeek??>
                    <div class="row g-2">
                        <div class="col-6"><@trendMetric label=c.t("cabinet.state.energy") cur=comparison.currentWeek.energy prev=(comparison.previousWeek.energy)!0.0 hasPrevious=comparison.previousWeek??/></div>
                        <div class="col-6"><@trendMetric label=c.t("cabinet.state.clarity") cur=comparison.currentWeek.clarity prev=(comparison.previousWeek.clarity)!0.0 hasPrevious=comparison.previousWeek??/></div>
                        <div class="col-6"><@trendMetric label=c.t("cabinet.state.stress") cur=comparison.currentWeek.stress prev=(comparison.previousWeek.stress)!0.0 hasPrevious=comparison.previousWeek?? isInverse=true/></div>
                        <div class="col-6"><@trendMetric label=c.t("cabinet.state.sleep") cur=comparison.currentWeek.sleep prev=(comparison.previousWeek.sleep)!0.0 hasPrevious=comparison.previousWeek??/></div>
                    </div>
                <#else>
                    <p class="text-secondary mb-0">${c.t("progress.noData")}</p>
                </#if>
            </section>
        </div>
    </div>

    <!-- Таблица истории -->
    <#if historyPage.content?has_content>
        <h3 class="h5 mt-4 mb-3">${c.t("cabinet.state.history.title")}</h3>
        <div class="be-table-wrap mb-3">
            <table class="be-table be-table--stack">
                <thead>
                <tr>
                    <th>${c.t("cabinet.state.history.date")}</th>
                    <th>${c.t("cabinet.state.history.energy")}</th>
                    <th>${c.t("cabinet.state.history.clarity")}</th>
                    <th>${c.t("cabinet.state.history.stress")}</th>
                    <th>${c.t("cabinet.state.history.sleep")}</th>
                    <th>${c.t("cabinet.state.history.notes")}</th>
                </tr>
                </thead>
                <tbody>
                <#list historyPage.content as item>
                    <tr>
                        <td data-label="${c.t("cabinet.state.history.date")}" class="text-nowrap fw-bold">${f.date(item.assessmentDate)}</td>
                        <td data-label="${c.t("cabinet.state.history.energy")}">${item.energyLevel}</td>
                        <td data-label="${c.t("cabinet.state.history.clarity")}">${item.mentalClarity}</td>
                        <td data-label="${c.t("cabinet.state.history.stress")}">${item.stressLevel}</td>
                        <td data-label="${c.t("cabinet.state.history.sleep")}">${item.sleepQuality}</td>
                        <td data-label="${c.t("cabinet.state.history.notes")}" class="text-secondary">${(item.notes)!'—'}</td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>

        <@pg.pager page=historyPage url="/cabinet/state"/>

        <div class="disclaimer mt-3">
            <i class="bi bi-info-circle text-primary fs-5"></i> ${c.t("cabinet.state.disclaimer")}
        </div>
    </#if>
</@c.cabinet>