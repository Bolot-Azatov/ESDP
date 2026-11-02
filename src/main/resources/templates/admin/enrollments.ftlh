<#import "/spring.ftl" as spring>
<#import "../layout.ftlh" as l>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title="Управление доступами">

    <section class="section">
        <div class="wrap">

            <div style="margin-bottom: 24px;">
                <span class="eyebrow">Администрирование</span>
                <h1 class="h2">Доступы к курсам</h1>
            </div>

            <#if grantSuccess??>
                <div class="alert alert--success"
                     style="margin-bottom: 16px;">
                    ${grantSuccess}
                </div>
            </#if>

            <#if enrollmentSuccess??>
                <div class="alert alert--success"
                     style="margin-bottom: 16px;">
                    ${enrollmentSuccess}
                </div>
            </#if>

            <#if enrollmentError??>
                <div class="alert alert--error"
                     style="margin-bottom: 16px;">
                    ${enrollmentError}
                </div>
            </#if>

            <div class="card" style="margin-bottom: 24px;">

                <h2>Выдать доступ</h2>

                <form method="post" action="/admin/enrollments">

                    <#if _csrf??>
                        <input type="hidden"
                               name="${_csrf.parameterName}"
                               value="${_csrf.token}"/>
                    </#if>

                    <div class="form-group">
                        <label for="grantEmail">Email ученика</label>

                        <input class="input"
                               type="email"
                               id="grantEmail"
                               name="email"
                               value="${grantAccessForm.email!''}"
                               placeholder="student@example.com"
                               required>

                        <@spring.bind "grantAccessForm.email"/>
                        <#list spring.status.errorMessages as error>
                            <span class="field-error">${error}</span>
                        </#list>
                    </div>

                    <div class="form-group">
                        <label for="grantCourse">Курс</label>

                        <select class="input"
                                id="grantCourse"
                                name="courseId"
                                required>

                            <#list courses as course>
                                <option value="${course.id?c}"
                                        data-days="${course.accessDurationDays?c}"
                                        <#if grantAccessForm.courseId??
                                && grantAccessForm.courseId == course.id>
                                selected
                                        </#if>>
                                    ${course.title}
                                </option>
                            </#list>

                        </select>

                        <@spring.bind "grantAccessForm.courseId"/>
                        <#list spring.status.errorMessages as error>
                            <span class="field-error">${error}</span>
                        </#list>
                    </div>

                    <div class="form-group">
                        <label for="grantDays">
                            Срок доступа (дней)
                        </label>

                        <input class="input"
                               type="number"
                               id="grantDays"
                               name="days"
                               min="1"
                               value="<#if grantAccessForm.days??>${grantAccessForm.days?c}</#if>"
                               required>

                        <@spring.bind "grantAccessForm.days"/>
                        <#list spring.status.errorMessages as error>
                            <span class="field-error">${error}</span>
                        </#list>
                    </div>

                    <div class="form-group">
                        <label for="grantSource">
                            Источник доступа
                        </label>

                        <select class="input"
                                id="grantSource"
                                name="sourceType">

                            <option value="MANUAL"
                                    <#if grantAccessForm.sourceType??
                            && grantAccessForm.sourceType == "MANUAL">
                            selected
                                    </#if>>
                                Вручную
                            </option>

                            <option value="CORPORATE"
                                    <#if grantAccessForm.sourceType??
                            && grantAccessForm.sourceType == "CORPORATE">
                            selected
                                    </#if>>
                                Корпоративный
                            </option>

                            <option value="GIFT"
                                    <#if grantAccessForm.sourceType??
                            && grantAccessForm.sourceType == "GIFT">
                            selected
                                    </#if>>
                                Подарок
                            </option>

                        </select>

                        <@spring.bind "grantAccessForm.sourceType"/>
                        <#list spring.status.errorMessages as error>
                            <span class="field-error">${error}</span>
                        </#list>
                    </div>

                    <button type="submit"
                            class="btn btn--primary"
                            <#if !courses?has_content>disabled</#if>>
                        Выдать доступ
                    </button>

                </form>
            </div>

            <script>
                const grantCourse = document.getElementById("grantCourse");
                const grantDays = document.getElementById("grantDays");

                if (grantCourse && grantDays) {
                    grantCourse.addEventListener("change", function () {
                        const selected = this.options[this.selectedIndex];

                        if (selected) {
                            grantDays.value = selected.dataset.days || "";
                        }
                    });
                }
            </script>

            <form method="get"
                  action="/admin/enrollments"
                  class="card"
                  style="margin-bottom: 24px;">

                <label for="courseId">Фильтр по курсу</label>

                <select id="courseId"
                        name="courseId"
                        class="input">

                    <option value="">Все курсы</option>

                    <#list courses as course>
                        <option value="${course.id?c}"
                                <#if selectedCourseId??
                        && selectedCourseId == course.id>
                        selected
                                </#if>>
                            ${course.title}
                        </option>
                    </#list>

                </select>

                <button type="submit" class="btn btn--primary">
                    Показать
                </button>

                <a href="/admin/enrollments"
                   class="btn btn-secondary">
                    Сбросить
                </a>
            </form>


            <#if page.content?has_content>

                <div class="card admin-table-wrap">

                    <table class="admin-table">

                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Ученик</th>
                            <th>Email</th>
                            <th>Курс</th>
                            <th>Источник</th>
                            <th>Начало</th>
                            <th>Окончание</th>
                            <th>Статус</th>
                            <th>Куратор</th>
                        </tr>
                        </thead>

                        <tbody>

                        <#list page.content as e>
                            <tr>

                                <td>#${e.id?c}</td>

                                <td>${e.studentName}</td>

                                <td>${e.email}</td>

                                <td>${e.courseTitle}</td>

                                <td>
                                    <#if e.sourceType == "PURCHASE">
                                        Покупка
                                    <#elseif e.sourceType == "CORPORATE">
                                        Корпоративный
                                    <#elseif e.sourceType == "GIFT">
                                        Подарок
                                    <#elseif e.sourceType == "MANUAL">
                                        Вручную
                                    <#else>
                                        ${e.sourceType}
                                    </#if>
                                </td>

                                <td>
                                    ${f.dateTime(e.accessStartDate)}
                                </td>

                                <td>
                                    ${f.dateTime(e.accessEndDate)}
                                </td>

                                <td>

                                    <#if e.status == "ACTIVE">

                                        <span style="color: var(--moss);
                                                     font-weight: 600;">
                                            Активен
                                        </span>

                                    <#elseif e.status == "BLOCKED">

                                        <span style="color: #C62828;
                                                     font-weight: 600;">
                                            Заблокирован
                                        </span>

                                    <#elseif e.status == "EXPIRED">

                                        <span style="color: var(--color-muted);">
                                            Истёк
                                        </span>

                                    <#else>

                                        ${e.status}

                                    </#if>

                                    <#if e.status == "ACTIVE"
                                    || e.status == "BLOCKED">

                                        <form method="post"
                                              action="/admin/enrollments/${e.id?c}/toggle"
                                              style="margin-top: 8px;">

                                            <#if _csrf??>
                                                <input type="hidden"
                                                       name="${_csrf.parameterName}"
                                                       value="${_csrf.token}"/>
                                            </#if>

                                            <button type="submit"
                                                    class="btn btn-secondary sm">

                                                <#if e.status == "BLOCKED">
                                                    Вернуть
                                                <#else>
                                                    Заблокировать
                                                </#if>

                                            </button>

                                        </form>

                                    </#if>

                                </td>

                                <td>

                                    <div style="margin-bottom: 8px;">
                                        ${e.curatorName}
                                    </div>

                                    <form method="post"
                                          action="/admin/enrollments/${e.id?c}/curator">

                                        <#if _csrf??>
                                            <input type="hidden"
                                                   name="${_csrf.parameterName}"
                                                   value="${_csrf.token}"/>
                                        </#if>

                                        <select name="curatorId"
                                                class="input"
                                                style="min-width: 160px;
                                                       margin-bottom: 8px;">

                                            <option value="">
                                                Не назначен
                                            </option>

                                            <#list curators as curator>

                                                <option value="${curator.id?c}"
                                                        <#if e.curatorId??
                                                && e.curatorId == curator.id>
                                                selected
                                                        </#if>>

                                                    ${curator.firstName}
                                                    ${curator.lastName}

                                                </option>

                                            </#list>

                                        </select>

                                        <button type="submit"
                                                class="btn btn-secondary sm">
                                            Назначить
                                        </button>

                                    </form>

                                </td>

                            </tr>
                        </#list>

                        </tbody>
                    </table>

                </div>


                <#assign extra = "">

                <#if selectedCourseId??>
                    <#assign extra = "courseId=" + selectedCourseId?c + "&">
                </#if>


                <@pg.pager
                page=page
                url="/admin/enrollments"
                extra=extra
                />

            <#else>

                <div class="card" style="text-align: center;">
                    <p>Доступы к курсам не найдены</p>
                </div>

            </#if>

        </div>
    </section>

</@l.main>
