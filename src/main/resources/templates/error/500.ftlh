<#import "_page.ftlh" as e>
<#import "../macros/i18n.ftlh" as i>

<@e.page code="500">
    <button type="button" class="btn btn-outline-light btn-lg" onclick="location.reload()">
        <i class="bi bi-arrow-clockwise me-1"></i> ${i.t("error.reload")}
    </button>
</@e.page>
