<#import "../layout.ftlh" as l>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin-form.ftlh" as af>

<#if productId??>
    <#assign pageTitle = c.t("admin.products.editTitle")>
    <#assign formAction = "/admin/products/" + productId?c>
<#else>
    <#assign pageTitle = c.t("admin.products.newTitle")>
    <#assign formAction = "/admin/products">
</#if>

<@l.main title=pageTitle>
    <link rel="stylesheet" href="/css/admin-courses.css">

    <section class="section">
        <div class="wrap">
            <div class="courses-head">
                <div>
                    <span class="eyebrow">${c.t("admin.eyebrow")}</span>
                    <h1 class="h2">${pageTitle}</h1>
                </div>
                <a href="/admin/products" class="admin-btn">${c.t("admin.products.back")}</a>
            </div>

            <form enctype="multipart/form-data" method="post" action="${formAction}" class="card admin-form course-form">
                <@af.errors "productForm"/>
                <#if _csrf??>
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                </#if>

                <label class="field">
                    ${c.t("admin.products.field.title")}
                    <input class="input" type="text" name="title" maxlength="255" value="${(productForm.title)!''}">
                    <@af.errors "productForm.title"/>
                </label>

                <label class="field">
                    ${c.t("admin.products.col.type")}
                    <select class="input" name="productType">
                        <option value="">${c.t("admin.products.typePlaceholder")}</option>
                        <#list productTypes as type>
                            <option value="${type.name()}" <#if productForm.productType?? && productForm.productType == type>selected</#if>>
                                ${c.t("admin.products.type." + type)}
                            </option>
                        </#list>
                    </select>
                    <@af.errors "productForm.productType"/>
                </label>

                <label class="field">
                    ${c.t("admin.description")}
                    <textarea class="input" name="description" data-rich-editor="280" rows="6">${(productForm.description)!''}</textarea>
                    <@af.errors "productForm.description"/>
                </label>

                <label class="field">
                    ${c.t("admin.courseForm.cover")}
                    <input class="input" type="text" name="coverUrl" maxlength="255" value="${(productForm.coverUrl)!''}" placeholder="/images/covers/product1.jpg">
                    <@af.errors "productForm.coverUrl"/>
                    <input class="input" type="file" name="coverFile" accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp">
                    <span class="adm-hint">${c.t("admin.upload.keepExisting")}</span>
                </label>

                <label class="field">
                    ${c.t("admin.products.field.pdf")}
                    <input type="hidden" name="fileUrl" value="${(productForm.fileUrl)!''}">
                    <input class="input" type="file" name="pdfFile" accept="application/pdf,.pdf">
                    <#if (productForm.fileUrl)?has_content>
                        <span class="adm-hint">${c.t("admin.products.pdfUploaded")} · ${c.t("admin.upload.keepExisting")}</span>
                    <#else>
                        <span class="adm-hint">${c.t("admin.products.pdfHint")}</span>
                    </#if>
                    <@af.errors "productForm.fileUrl"/>
                </label>

                <div class="course-form__row">
                    <label class="field">
                        ${c.t("admin.courses.col.price")}
                        <input class="input" type="number" step="0.01" min="0" name="price"
                               value="<#if productForm.price??>${productForm.price?c}</#if>">
                        <@af.errors "productForm.price"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.courseForm.currency")}
                        <select class="input" name="currency">
                            <#list currencies as currency>
                                <option value="${currency}" <#if (productForm.currency!'') == currency>selected</#if>>${currency}</option>
                            </#list>
                        </select>
                        <@af.errors "productForm.currency"/>
                    </label>

                    <label class="field">
                        ${c.t("admin.courseForm.sortOrder")}
                        <input class="input" type="number" min="0" name="sortOrder"
                               value="<#if productForm.sortOrder??>${productForm.sortOrder?c}</#if>">
                        <@af.errors "productForm.sortOrder"/>
                    </label>
                </div>

                <label class="course-form__check">
                    <input type="checkbox" name="isPublished" value="true" <#if (productForm.isPublished)!false>checked</#if>>
                    ${c.t("admin.products.published")}
                </label>

                <div class="course-form__buttons">
                    <button type="submit" class="admin-btn">${c.t("admin.save")}</button>
                    <a href="/admin/products" class="admin-btn">${c.t("admin.cancel")}</a>
                </div>
            </form>
        </div>
    </section>
    <@af.formatToolbar/>
    <script src="/js/unsaved-guard.js" defer></script>
</@l.main>