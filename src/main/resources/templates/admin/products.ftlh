<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>
<#import "../macros/format.ftlh" as f>
<#import "../macros/pagination.ftlh" as pg>

<#assign crumbs = [
    {"label": c.t("admin.menu.dashboard"), "url": "/admin"},
    {"label": c.t("admin.products.title"), "url": ""}
]>

<@a.admin title=c.t("admin.products.title")
active="products"
crumbs=crumbs
topActionUrl="/admin/products/new"
topActionLabel=c.t("admin.products.new")>

    <#if productMessage??>
        <div class="be-alert be-alert--success mb-3" role="status">
            <i class="bi bi-check-circle" aria-hidden="true"></i>
            <span>${productMessage}</span>
        </div>
    </#if>

    <#if products?has_content>
        <div class="be-table-wrap mb-3">
            <table class="be-table adm-table be-table--stack be-table--stack-xl">
                <thead>
                <tr>
                    <th>${c.t("admin.courses.col.order")}</th>
                    <th>${c.t("admin.title")}</th>
                    <th>${c.t("admin.products.col.type")}</th>
                    <th>${c.t("admin.courses.col.price")}</th>
                    <th>${c.t("admin.products.col.file")}</th>
                    <th>${c.t("admin.status")}</th>
                    <th>${c.t("admin.courses.col.actions")}</th>
                </tr>
                </thead>
                <tbody>
                <#list products as product>
                    <tr>
                        <td data-label="${c.t("admin.courses.col.order")}">
                            <span class="num-pill d-inline-grid" style="width:34px;height:34px">${product.sortOrder}</span>
                        </td>
                        <td data-label="${c.t("admin.title")}" class="text-break">
                            <strong>${product.title}</strong>
                        </td>
                        <td data-label="${c.t("admin.products.col.type")}">
                            ${c.t("admin.products.type." + product.productType)}
                        </td>
                        <td data-label="${c.t("admin.courses.col.price")}">
                            ${f.money(product.price, product.currency)}
                        </td>
                        <td data-label="${c.t("admin.products.col.file")}">
                            <#if product.fileUrl?has_content>
                                <span class="tag tag--success">${c.t("admin.products.fileAttached")}</span>
                            <#else>
                                <span class="tag">${c.t("admin.products.fileMissing")}</span>
                            </#if>
                        </td>
                        <td data-label="${c.t("admin.status")}">
                            <form method="post" action="/admin/products/${product.id?c}/publish"
                                  class="state-switch form-check form-switch">
                                <#if _csrf??>
                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                </#if>
                                <input class="form-check-input" type="checkbox" role="switch"
                                       id="product-publish-${product.id?c}"
                                       <#if product.isPublished>checked</#if>
                                       data-auto-submit aria-label="${c.t("admin.status")}">
                                <label class="form-check-label" for="product-publish-${product.id?c}">
                                    <#if product.isPublished>${c.t("admin.courses.published")}<#else>${c.t("admin.courses.draft")}</#if>
                                </label>
                            </form>
                        </td>
                        <td data-label="${c.t("admin.courses.col.actions")}">
                            <div class="row-actions d-flex flex-wrap gap-2 justify-content-end">
                                <a href="/admin/products/${product.id?c}/edit" class="btn btn-sm btn-outline-primary">
                                    ${c.t("admin.edit")}
                                </a>
                            </div>
                        </td>
                    </tr>
                </#list>
                </tbody>
            </table>
        </div>
        <@pg.pager page=page url="/admin/products" extra=""/>
    <#else>
        <div class="be-empty">
            <div class="be-empty__icon"><i class="bi bi-box-seam"></i></div>
            <h2 class="h4">${c.t("admin.products.empty")}</h2>
            <a href="/admin/products/new" class="btn btn-primary mt-2">${c.t("admin.products.new")}</a>
        </div>
    </#if>
</@a.admin>
