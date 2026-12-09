<#import "layout.ftlh" as l>
<#import "macros/cabinet.ftlh" as c>

<@l.main title=c.t("lesson.unavailable.title") redesign=true pages=true>

    <header class="page-head">
        <div class="container">
            <nav aria-label="breadcrumb">
                <ol class="breadcrumb mb-0">
                    <li class="breadcrumb-item"><a href="/">${c.t("course.crumbs.home")}</a></li>
                    <li class="breadcrumb-item"><a href="/courses">${c.t("course.crumbs.courses")}</a></li>
                    <li class="breadcrumb-item active" aria-current="page">${c.t("lesson.unavailable.title")}</li>
                </ol>
            </nav>
            <h1>${c.t("lesson.unavailable.title")}</h1>
        </div>
    </header>

    <section class="section section--gray py-5">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-lg-7 col-xl-6">
                    <div class="be-empty">
                        <div class="be-empty__icon"><i class="bi bi-lock"></i></div>
                        <h2 class="h4 mb-2">${c.t("lesson.unavailable.title")}</h2>
                        <p>${c.t("lesson.unavailable.text")}</p>
                        <div class="d-flex flex-wrap justify-content-center gap-2">
                            <#if courseId??>
                                <a href="/courses/${courseId?c}" class="btn btn-primary">
                                    ${c.t("lesson.unavailable.toCourse")} <i class="bi bi-arrow-right ms-1"></i>
                                </a>
                            </#if>
                            <a href="/courses" class="btn btn-outline-primary">
                                ${c.t("lesson.unavailable.allCourses")}
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

</@l.main>