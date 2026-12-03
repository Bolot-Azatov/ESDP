<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/pagination.ftlh" as pg>

<@l.main title=c.t("admin.products.title")>
    <link rel="stylesheet" href="/css/admin-courses.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${c.t("admin.products.title")}</h1>
                </div>
                <a href="/admin/products/new" class="admin-btn">${c.t("admin.products.new")}</a>
            </div>

            <#if productMessage??>
                <div class="alert alert--success">${productMessage}</div>
            </#if>

            <#if products?has_content>
                <div class="card courses-table-wrap">
                    <table class="admin-table">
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
                                <td>${product.sortOrder}</td>
                                <td><strong>${product.title}</strong></td>
                                <td>${c.t("admin.products.type." + product.productType)}</td>
                                <td>${product.price} ${product.currency}</td>
                                <td>
                                    <#if product.fileUrl?has_content>
                                        <span class="courses-status courses-status--on">${c.t("admin.products.fileAttached")}</span>
                                    <#else>
                                        <span class="courses-status courses-status--off">${c.t("admin.products.fileMissing")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <#if product.isPublished>
                                        <span class="courses-status courses-status--on">${c.t("admin.courses.published")}</span>
                                    <#else>
                                        <span class="courses-status courses-status--off">${c.t("admin.courses.draft")}</span>
                                    </#if>
                                </td>
                                <td>
                                    <div class="courses-actions">
                                        <a href="/admin/products/${product.id?c}/edit" class="admin-btn">${c.t("admin.edit")}</a>
                                        <form method="post" action="/admin/products/${product.id?c}/publish">
                                            <#if _csrf??>
                                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            </#if>
                                            <#if product.isPublished>
                                                <button type="submit" class="admin-btn admin-btn--danger">${c.t("admin.courses.unpublish")}</button>
                                            <#else>
                                                <button type="submit" class="admin-btn">${c.t("admin.courses.publish")}</button>
                                            </#if>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>

                <@pg.pager page=page url="/admin/products" extra=""/>
            <#else>
                <div class="card">${c.t("admin.products.empty")}</div>
            </#if>
        </div>
    </section>
</@l.main>
