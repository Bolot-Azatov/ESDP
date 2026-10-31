<#import "layout.ftlh" as l>
<#import "macros/cabinet.ftlh" as c>
<@l.main title=c.t("lesson.unavailable.title")>
    <section class="section">
        <div class="wrap">
            <h1 class="h2">${c.t("lesson.unavailable.title")}</h1>
            <p>${c.t("lesson.unavailable.text")}</p>
            <p>
                <a href="/courses/${courseId}" class="btn btn--primary">${c.t("lesson.unavailable.toCourse")}</a>
                <a href="/courses" class="btn">${c.t("lesson.unavailable.allCourses")}</a>
            </p>
        </div>
    </section>
</@l.main>