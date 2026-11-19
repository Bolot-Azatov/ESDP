<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@c.cabinet title=c.t("cabinet.state.title") active="state">
    <style>
        .state-slider {
            -webkit-appearance: none;
            appearance: none;
            width: 100%;
            height: 8px;
            border-radius: 999px;
            outline: none;
            padding: 0 !important;
            border: none !important;
            margin: 10px 0 6px !important;
            cursor: pointer;
        }

        /* Ползунок в Chrome, Safari, Edge */
        .state-slider::-webkit-slider-thumb {
            -webkit-appearance: none;
            appearance: none;
            width: 22px;
            height: 22px;
            border-radius: 50%;
            background: var(--moss);
            cursor: pointer;
            border: 2px solid var(--w);
            box-shadow: 0 1px 4px rgba(20, 48, 58, 0.25);
            transition: transform 0.1s ease;
        }

        .state-slider::-webkit-slider-thumb:hover {
            transform: scale(1.15);
        }

        /* Ползунок в Firefox */
        .state-slider::-moz-range-thumb {
            width: 22px;
            height: 22px;
            border-radius: 50%;
            background: var(--moss);
            cursor: pointer;
            border: 2px solid var(--w);
            box-shadow: 0 1px 4px rgba(20, 48, 58, 0.25);
        }
    </style>

    <div style="max-width: 680px; display: flex; flex-direction: column; gap: 20px;">

        <div>
            <span class="eyebrow">${c.t("cabinet.state.eyebrow")}</span>
            <h1 class="h2" style="margin: 0 0 8px;">${c.t("cabinet.state.title")}</h1>
            <p class="muted" style="margin: 0;">${c.t("cabinet.state.subtitle", scaleMin?c, scaleMax?c)}</p>
        </div>

        <#if stateSaved?? && stateSaved>
            <div class="alert alert--success">
                ${c.t("cabinet.state.saved")}
            </div>
        </#if>

        <form method="post" action="/cabinet/state" class="card" style="display: flex; flex-direction: column; gap: 24px;">
            <#if _csrf??>
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
            </#if>

            <!-- Энергия -->
            <div>
                <div style="display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px;">
                    <label for="energyLevel" style="margin: 0; font-weight: 600;">
                        ${c.t("cabinet.state.energy")}
                    </label>
                    <output id="energyVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.energyLevel!scaleMiddle}</output>
                </div>
                <input type="range" id="energyLevel" name="energyLevel" min="${scaleMin?c}" max="${scaleMax?c}" step="1"
                       class="state-slider"
                       value="${stateForm.energyLevel!scaleMiddle}">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>${scaleMin?c} — ${c.t("cabinet.state.min")}</span>
                    <span>${scaleMax?c} — ${c.t("cabinet.state.max")}</span>
                </div>
                <@spring.bind "stateForm.energyLevel"/>
                <#list spring.status.errorMessages as error>
                    <span class="field-error">${error}</span>
                </#list>
            </div>

            <!-- Ясность ума -->
            <div>
                <div style="display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px;">
                    <label for="mentalClarity" style="margin: 0; font-weight: 600;">
                        ${c.t("cabinet.state.clarity")}
                    </label>
                    <output id="clarityVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.mentalClarity!scaleMiddle}</output>
                </div>
                <input type="range" id="mentalClarity" name="mentalClarity" min="${scaleMin?c}" max="${scaleMax?c}" step="1"
                       class="state-slider"
                       value="${stateForm.mentalClarity!scaleMiddle}">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>${scaleMin?c} — ${c.t("cabinet.state.min")}</span>
                    <span>${scaleMax?c} — ${c.t("cabinet.state.max")}</span>
                </div>
                <@spring.bind "stateForm.mentalClarity"/>
                <#list spring.status.errorMessages as error>
                    <span class="field-error">${error}</span>
                </#list>
            </div>

            <!-- Уровень стресса -->
            <div>
                <div style="display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px;">
                    <label for="stressLevel" style="margin: 0; font-weight: 600;">
                        ${c.t("cabinet.state.stress")}
                    </label>
                    <output id="stressVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.stressLevel!scaleMiddle}</output>
                </div>
                <input type="range" id="stressLevel" name="stressLevel" min="${scaleMin?c}" max="${scaleMax?c}" step="1"
                       class="state-slider"
                       value="${stateForm.stressLevel!scaleMiddle}">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>${scaleMin?c} — ${c.t("cabinet.state.stressMin")}</span>
                    <span>${scaleMax?c} — ${c.t("cabinet.state.stressMax")}</span>
                </div>
                <@spring.bind "stateForm.stressLevel"/>
                <#list spring.status.errorMessages as error>
                    <span class="field-error">${error}</span>
                </#list>
            </div>

            <!-- Качество сна -->
            <div>
                <div style="display: flex; justify-content: space-between; align-items: baseline; margin-bottom: 6px;">
                    <label for="sleepQuality" style="margin: 0; font-weight: 600;">
                        ${c.t("cabinet.state.sleep")}
                    </label>
                    <output id="sleepVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.sleepQuality!scaleMiddle}</output>
                </div>
                <input type="range" id="sleepQuality" name="sleepQuality" min="${scaleMin?c}" max="${scaleMax?c}" step="1"
                       class="state-slider"
                       value="${stateForm.sleepQuality!scaleMiddle}">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>${scaleMin?c} — ${c.t("cabinet.state.min")}</span>
                    <span>${scaleMax?c} — ${c.t("cabinet.state.max")}</span>
                </div>
                <@spring.bind "stateForm.sleepQuality"/>
                <#list spring.status.errorMessages as error>
                    <span class="field-error">${error}</span>
                </#list>
            </div>

            <!-- Заметка -->
            <div>
                <label for="notes" style="font-weight: 600; margin-bottom: 6px;">
                    ${c.t("cabinet.state.notes")}
                </label>
                <textarea id="notes" name="notes" class="input" rows="3" maxlength="1000"
                          placeholder="${c.t("cabinet.state.notesPlaceholder")}">${stateForm.notes!''}</textarea>
                <@spring.bind "stateForm.notes"/>
                <#list spring.status.errorMessages as error>
                    <span class="field-error">${error}</span>
                </#list>
            </div>

            <button type="submit" class="btn btn--primary" style="align-self: flex-start;">
                <#if hasToday>${c.t("cabinet.state.update")}<#else>${c.t("cabinet.state.submit")}</#if>
            </button>
        </form>

        <!-- Блок сравнения средних за 7 дней -->
        <#if comparison.currentWeek??>
            <div class="card" style="display: flex; flex-direction: column; gap: 14px;">
                <div style="display: flex; justify-content: space-between; align-items: baseline; flex-wrap: wrap; gap: 8px;">
                    <h2 style="margin: 0; font-size: 18px;">${c.t("cabinet.state.dynamicsTitle")}</h2>
                    <span class="muted" style="font-size: 13px;">${c.t("cabinet.state.dynamicsSubtitle")}</span>
                </div>

                <#macro trend cur prev=0.0 isInverse=false>
                    <#if (prev > 0)>
                        <#local diff = cur - prev>
                        <#if (diff > 0.05)>
                            <span style="font-weight: 700; color: <#if isInverse>#C62828<#else>var(--moss)</#if>;">↑ ${cur?string["0.0"]} <small style="font-weight: 400; color: var(--mut);">(${prev?string["0.0"]})</small></span>
                        <#elseif (diff < -0.05)>
                            <span style="font-weight: 700; color: <#if isInverse>var(--moss)<#else>#C62828</#if>;">↓ ${cur?string["0.0"]} <small style="font-weight: 400; color: var(--mut);">(${prev?string["0.0"]})</small></span>
                        <#else>
                            <span style="font-weight: 700; color: var(--mut);">= ${cur?string["0.0"]} <small style="font-weight: 400; color: var(--mut);">(${prev?string["0.0"]})</small></span>
                        </#if>
                    <#else>
                        <span style="font-weight: 700; color: var(--moss);">${cur?string["0.0"]}</span>
                    </#if>
                </#macro>

                <div class="grid" style="grid-template-columns: repeat(auto-fit, minmax(130px, 1fr)); gap: 12px;">
                    <div style="background: var(--bg); padding: 12px; border-radius: 10px; border: 1px solid var(--line);">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.state.energy")}</span>
                        <div style="font-size: 16px; margin-top: 4px;">
                            <@trend cur=comparison.currentWeek.energy prev=(comparison.previousWeek.energy)!0.0/>
                        </div>
                    </div>

                    <div style="background: var(--bg); padding: 12px; border-radius: 10px; border: 1px solid var(--line);">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.state.clarity")}</span>
                        <div style="font-size: 16px; margin-top: 4px;">
                            <@trend cur=comparison.currentWeek.clarity prev=(comparison.previousWeek.clarity)!0.0/>
                        </div>
                    </div>

                    <div style="background: var(--bg); padding: 12px; border-radius: 10px; border: 1px solid var(--line);">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.state.stress")}</span>
                        <div style="font-size: 16px; margin-top: 4px;">
                            <@trend cur=comparison.currentWeek.stress prev=(comparison.previousWeek.stress)!0.0 isInverse=true/>
                        </div>
                    </div>

                    <div style="background: var(--bg); padding: 12px; border-radius: 10px; border: 1px solid var(--line);">
                        <span class="muted" style="font-size: 12px; display: block;">${c.t("cabinet.state.sleep")}</span>
                        <div style="font-size: 16px; margin-top: 4px;">
                            <@trend cur=comparison.currentWeek.sleep prev=(comparison.previousWeek.sleep)!0.0/>
                        </div>
                    </div>
                </div>
            </div>
        </#if>

        <!-- Таблица истории записей -->
        <#if historyPage.content?has_content>
            <div class="card" style="padding: 0; overflow-x: auto;">
                <table style="width: 100%; border-collapse: collapse; text-align: left; font-size: 14px;">
                    <thead>
                    <tr style="border-bottom: 2px solid var(--line);">
                        <th style="padding: 12px 14px;">${c.t("cabinet.state.history.date")}</th>
                        <th style="padding: 12px 10px; text-align: center;">${c.t("cabinet.state.history.energy")}</th>
                        <th style="padding: 12px 10px; text-align: center;">${c.t("cabinet.state.history.clarity")}</th>
                        <th style="padding: 12px 10px; text-align: center;">${c.t("cabinet.state.history.stress")}</th>
                        <th style="padding: 12px 10px; text-align: center;">${c.t("cabinet.state.history.sleep")}</th>
                        <th style="padding: 12px 14px;">${c.t("cabinet.state.history.notes")}</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#list historyPage.content as item>
                        <tr style="border-bottom: 1px solid var(--line);">
                            <td style="padding: 12px 14px; font-weight: 600; white-space: nowrap;">
                                ${f.date(item.assessmentDate)}
                            </td>
                            <td style="padding: 12px 10px; text-align: center; font-weight: 700; color: var(--moss);">${item.energyLevel}</td>
                            <td style="padding: 12px 10px; text-align: center; font-weight: 700; color: var(--moss);">${item.mentalClarity}</td>
                            <td style="padding: 12px 10px; text-align: center; font-weight: 700; color: var(--ink);">${item.stressLevel}</td>
                            <td style="padding: 12px 10px; text-align: center; font-weight: 700; color: var(--moss);">${item.sleepQuality}</td>
                            <td style="padding: 12px 14px; color: var(--mut); max-width: 260px; overflow-wrap: anywhere;">
                                ${(item.notes)!'—'}
                            </td>
                        </tr>
                    </#list>
                    </tbody>
                </table>
            </div>

            <@pg.pager page=historyPage url="/cabinet/state"/>

            <!-- Обязательное примечание из ТЗ -->
            <p style="font-size: 13px; color: var(--mut); margin: 4px 0 0; text-align: center;">
                ${c.t("cabinet.state.disclaimer")}
            </p>
        </#if>
    </div>

    <script>
        function updateSlider(slider, outputId) {
            const min = parseFloat(slider.min) || 1;
            const max = parseFloat(slider.max) || 10;
            const val = parseFloat(slider.value) || min;
            const percent = ((val - min) / (max - min)) * 100;
            slider.style.background = 'linear-gradient(to right, var(--moss) 0%, var(--moss) ' + percent + '%, var(--mint) ' + percent + '%, var(--mint) 100%)';
            const out = document.getElementById(outputId);
            if (out) {
                out.value = slider.value;
            }
        }

        const sliders = [
            { id: 'energyLevel', out: 'energyVal' },
            { id: 'mentalClarity', out: 'clarityVal' },
            { id: 'stressLevel', out: 'stressVal' },
            { id: 'sleepQuality', out: 'sleepVal' }
        ];

        sliders.forEach(function (item) {
            const el = document.getElementById(item.id);
            if (el) {
                updateSlider(el, item.out);
                el.addEventListener('input', function () {
                    updateSlider(el, item.out);
                });
            }
        });
    </script>
</@c.cabinet>