<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>

<@c.cabinet title=c.t("cabinet.state.title") active="state">
    <div style="max-width: 680px; display: flex; flex-direction: column; gap: 20px;">

        <div>
            <span class="eyebrow">${c.t("cabinet.state.eyebrow")}</span>
            <h1 class="h2" style="margin: 0 0 8px;">${c.t("cabinet.state.title")}</h1>
            <p class="muted" style="margin: 0;">${c.t("cabinet.state.subtitle")}</p>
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
                    <output id="energyVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.energyLevel!5}</output>
                </div>
                <input type="range" id="energyLevel" name="energyLevel" min="1" max="10" step="1"
                       value="${stateForm.energyLevel!5}"
                       oninput="document.getElementById('energyVal').value = this.value"
                       style="width: 100%; margin: 6px 0; accent-color: var(--moss); cursor: pointer;">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>1 — ${c.t("cabinet.state.min")}</span>
                    <span>10 — ${c.t("cabinet.state.max")}</span>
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
                    <output id="clarityVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.mentalClarity!5}</output>
                </div>
                <input type="range" id="mentalClarity" name="mentalClarity" min="1" max="10" step="1"
                       value="${stateForm.mentalClarity!5}"
                       oninput="document.getElementById('clarityVal').value = this.value"
                       style="width: 100%; margin: 6px 0; accent-color: var(--moss); cursor: pointer;">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>1 — ${c.t("cabinet.state.min")}</span>
                    <span>10 — ${c.t("cabinet.state.max")}</span>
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
                    <output id="stressVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.stressLevel!5}</output>
                </div>
                <input type="range" id="stressLevel" name="stressLevel" min="1" max="10" step="1"
                       value="${stateForm.stressLevel!5}"
                       oninput="document.getElementById('stressVal').value = this.value"
                       style="width: 100%; margin: 6px 0; accent-color: var(--moss); cursor: pointer;">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>1 — ${c.t("cabinet.state.stressMin")}</span>
                    <span>10 — ${c.t("cabinet.state.stressMax")}</span>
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
                    <output id="sleepVal" style="font-size: 18px; font-weight: 700; color: var(--moss);">${stateForm.sleepQuality!5}</output>
                </div>
                <input type="range" id="sleepQuality" name="sleepQuality" min="1" max="10" step="1"
                       value="${stateForm.sleepQuality!5}"
                       oninput="document.getElementById('sleepVal').value = this.value"
                       style="width: 100%; margin: 6px 0; accent-color: var(--moss); cursor: pointer;">
                <div style="display: flex; justify-content: space-between; font-size: 12px; color: var(--mut);">
                    <span>1 — ${c.t("cabinet.state.min")}</span>
                    <span>10 — ${c.t("cabinet.state.max")}</span>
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
    </div>
</@c.cabinet>