<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>

<@l.main title="Проверка задания · ${sub.itemTitle}">
    <section class="section">
        <div class="wrap" style="max-width: 860px;">
            <div style="margin-bottom: 20px;">
                <a href="/curator/submissions" class="btn btn-secondary sm">← Назад ко всем заданиям</a>
            </div>

            <div class="adm-head" style="margin-bottom: 24px;">
                <div>
                    <span class="eyebrow">Проверка практического задания</span>
                    <h1 class="h2" style="margin-bottom: 4px;">${sub.itemTitle}</h1>
                    <p class="muted" style="margin: 0;">${sub.courseTitle} · Модуль ${sub.moduleNumber}. ${sub.moduleTitle}</p>
                </div>
            </div>

            <#if reviewError??>
                <div class="alert alert--error" style="margin-bottom: 20px;">
                    ${reviewError}
                </div>
            </#if>

            <!-- Карточка с данными ученика -->
            <div class="card" style="margin-bottom: 20px; padding: 20px;">
                <div style="display: flex; flex-wrap: wrap; justify-content: space-between; gap: 16px;">
                    <div>
                        <span style="font-size: 13px; color: var(--color-muted); display: block;">Ученик</span>
                        <b>${sub.studentName}</b> (${sub.studentEmail})
                    </div>
                    <div>
                        <span style="font-size: 13px; color: var(--color-muted); display: block;">Дата отправки</span>
                        ${f.dateTime(sub.createdAt)}
                    </div>
                    <div>
                        <span style="font-size: 13px; color: var(--color-muted); display: block;">Текущий статус</span>
                        <#if sub.status == "SUBMITTED">
                            <span class="tag" style="background: var(--mint); color: var(--moss); font-weight: 600;">Ждёт проверки</span>
                        <#elseif sub.status == "REVISION_NEEDED">
                            <span class="tag" style="background: #FCEBD0; color: #9A5B00; font-weight: 600;">На доработку</span>
                        <#elseif sub.status == "APPROVED">
                            <span class="tag" style="background: var(--moss); color: var(--w); font-weight: 600;">Принято</span>
                        <#else>
                            <span class="tag">${f.ruLabel(sub.status)}</span>
                        </#if>
                    </div>
                </div>
            </div>

            <!-- Текст задания -->
            <div class="card" style="margin-bottom: 20px; padding: 24px; background: var(--bg);">
                <h3 style="margin-bottom: 12px; font-size: 16px; color: var(--mut); text-transform: uppercase; letter-spacing: 0.05em;">
                    Условие задания
                </h3>
                <div style="font-size: 16px; line-height: 1.6; white-space: pre-line;">${sub.taskCondition}</div>
            </div>

            <!-- Ответ ученика -->
            <div class="card" style="margin-bottom: 24px; padding: 24px;">
                <h3 style="margin-bottom: 12px; font-size: 16px; color: var(--moss); text-transform: uppercase; letter-spacing: 0.05em;">
                    Ответ ученика
                </h3>
                <div style="font-size: 17px; line-height: 1.7; white-space: pre-line; background: var(--w); border: 1px solid var(--line); padding: 16px; border-radius: 8px;">${sub.studentAnswer}</div>
            </div>

            <!-- Форма проверки куратором -->
            <form method="post" action="/curator/submissions/${sub.id?c}/review" class="card" style="padding: 24px;">
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <h3 style="margin-bottom: 8px;">Решение куратора</h3>
                <p class="muted" style="margin-bottom: 16px; font-size: 14px;">
                    Если задание отправляется на доработку, обязательно опишите, что ученику необходимо исправить или дополнить.
                </p>

                <label class="field" style="margin-bottom: 20px;">
                    Комментарий куратора
                    <textarea class="input" name="feedback" rows="5" placeholder="Напишите обратную связь для ученика...">${sub.curatorFeedback!''}</textarea>
                </label>

                <div style="display: flex; flex-wrap: wrap; gap: 12px; align-items: center;">
                    <button type="submit" name="decision" value="APPROVED" class="btn btn--primary" style="padding: 10px 22px;">
                        ✓ Принять задание
                    </button>
                    <button type="submit" name="decision" value="REVISION_NEEDED" class="btn btn-secondary" style="padding: 10px 22px; color: #9A5B00; border-color: #E39B2D;">
                        На доработку
                    </button>
                    <a href="/curator/submissions" class="btn btn-secondary" style="margin-left: auto;">Отмена</a>
                </div>
            </form>
        </div>
    </section>
</@l.main>