<#import "/spring.ftl" as spring/>
<#import "../macros/cabinet.ftlh" as c>
<#import "../macros/admin.ftlh" as a>

<#macro fieldErrors path>
    <@spring.bind path/>
    <#list spring.status.errorMessages as error>
        <div class="invalid-feedback d-block">${error}</div>
    </#list>
</#macro>

<#function isFieldInvalid path>
    <@spring.bind path/>
    <#return spring.status.error>
</#function>

<#if productId??>
    <#assign pageTitle = c.t("admin.products.editTitle")>
    <#assign formAction = "/admin/products/" + productId?c>
    <#assign crumbs = [
    {"label": c.t("admin.menu.products"), "url": "/admin/products"},
    {"label": (productForm.title?has_content)?then(productForm.title, pageTitle), "url": ""}
    ]>
<#else>
    <#assign pageTitle = c.t("admin.products.newTitle")>
    <#assign formAction = "/admin/products">
    <#assign crumbs = [
    {"label": c.t("admin.menu.products"), "url": "/admin/products"},
    {"label": pageTitle, "url": ""}
    ]>
</#if>

<@a.admin title=pageTitle
active="products"
crumbs=crumbs
topActionUrl="/admin/products"
topActionLabel=c.t("admin.menu.products")
topActionIcon="bi-arrow-left"
css=["content.css"]
js=["unsaved-guard.js"]
hasRichEditor=true>

    <form enctype="multipart/form-data" method="post" action="${formAction}" data-dirty-form novalidate>
        <#if _csrf??>
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
        </#if>

        <#if productMessage??>
            <div class="be-alert be-alert--success mb-3">
                <i class="bi bi-check-circle"></i>
                <span>${productMessage}</span>
            </div>
        </#if>

        <@spring.bind "productForm"/>
        <#if spring.status.errorMessages?has_content>
            <div class="be-alert be-alert--error mb-3">
                <i class="bi bi-exclamation-circle"></i>
                <div>
                    <#list spring.status.errorMessages as error>
                        <div>${error}</div>
                    </#list>
                </div>
            </div>
        </#if>

        <div class="row g-3">
            <div class="col-xxl-8">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.main")}</h2>

                    <div class="row g-3 mt-1">
                        <div class="col-md-8">
                            <label class="form-label req" for="title">${c.t("admin.products.field.title")}</label>
                            <input type="text"
                                   class="form-control<#if isFieldInvalid("productForm.title")> is-invalid</#if>"
                                   id="title"
                                   name="title"
                                   value="${(productForm.title)!''}"
                                   maxlength="255">
                            <@fieldErrors "productForm.title"/>
                            <div class="char-count" data-count-for="title"></div>
                        </div>

                        <div class="col-md-4">
                            <label class="form-label req" for="productType">${c.t("admin.products.col.type")}</label>
                            <select class="form-select<#if isFieldInvalid("productForm.productType")> is-invalid</#if>"
                                    id="productType"
                                    name="productType">
                                <option value="">${c.t("admin.products.typePlaceholder")}</option>
                                <#list productTypes as type>
                                    <option value="${type.name()}"
                                            <#if productForm.productType?? && productForm.productType == type>selected</#if>>
                                        ${c.t("admin.products.type." + type)}
                                    </option>
                                </#list>
                            </select>
                            <@fieldErrors "productForm.productType"/>
                        </div>

                        <div class="col-12">
                            <label class="form-label" for="description">${c.t("admin.description")}</label>
                            <textarea class="form-control<#if isFieldInvalid("productForm.description")> is-invalid</#if>"
                                      id="description"
                                      name="description"
                                      data-rich-editor="280"
                                      rows="6">${(productForm.description)!''}</textarea>
                            <@fieldErrors "productForm.description"/>
                        </div>

                        <div class="col-6 col-md-4">
                            <label class="form-label req" for="price">${c.t("admin.courses.col.price")}</label>
                            <input type="number"
                                   class="form-control<#if isFieldInvalid("productForm.price")> is-invalid</#if>"
                                   id="price"
                                   name="price"
                                   step="0.01"
                                   min="0"
                                   value="<#if productForm.price??>${productForm.price?c}</#if>">
                            <@fieldErrors "productForm.price"/>
                        </div>

                        <div class="col-6 col-md-4">
                            <label class="form-label req" for="currency">${c.t("admin.courseForm.currency")}</label>
                            <select class="form-select<#if isFieldInvalid("productForm.currency")> is-invalid</#if>"
                                    id="currency"
                                    name="currency">
                                <#list currencies as currency>
                                    <option value="${currency}" <#if (productForm.currency!'') == currency>selected</#if>>${currency}</option>
                                </#list>
                            </select>
                            <@fieldErrors "productForm.currency"/>
                        </div>

                        <div class="col-12 col-md-4">
                            <label class="form-label" for="sortOrder">${c.t("admin.courseForm.sortOrder")}</label>
                            <input type="number"
                                   class="form-control<#if isFieldInvalid("productForm.sortOrder")> is-invalid</#if>"
                                   id="sortOrder"
                                   name="sortOrder"
                                   min="0"
                                   value="<#if productForm.sortOrder??>${productForm.sortOrder?c}</#if>">
                            <@fieldErrors "productForm.sortOrder"/>
                        </div>
                    </div>
                </section>
            </div>

            <div class="col-xxl-4">
                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.publishSection")}</h2>
                    <div class="form-check form-switch mt-2">
                        <input class="form-check-input"
                               type="checkbox"
                               role="switch"
                               id="isPublished"
                               name="isPublished"
                               value="true"
                               <#if (productForm.isPublished)!false>checked</#if>>
                        <label class="form-check-label fw-bold" for="isPublished">
                            ${c.t("admin.products.published")}
                        </label>
                    </div>
                    <#if productId?? && ((productForm.isPublished)!false)>
                        <a href="/products/${productId?c}" target="_blank" rel="noopener" class="btn btn-sm btn-outline-primary mt-3">
                            <i class="bi bi-box-arrow-up-right me-1"></i> ${c.t("admin.courses.onSite")}
                        </a>
                    </#if>
                </section>

                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.courseForm.coverSection")}</h2>
                    <p class="form-section__sub">${c.t("admin.courseForm.coverHint")}</p>

                    <div class="cover-preview mb-3" data-cover-preview>
                        <#if (productForm.coverUrl)?has_content>
                            <img src="${productForm.coverUrl}" alt="${(productForm.title)!''}">
                        <#else>
                            <i class="bi bi-box-seam"></i>
                        </#if>
                    </div>

                    <div class="mb-3">
                        <label class="form-label" for="coverUrl">${c.t("admin.courseForm.cover")}</label>
                        <input type="text"
                               class="form-control<#if isFieldInvalid("productForm.coverUrl")> is-invalid</#if>"
                               id="coverUrl"
                               name="coverUrl"
                               maxlength="255"
                               value="${(productForm.coverUrl)!''}"
                               placeholder="/images/covers/product1.jpg">
                        <@fieldErrors "productForm.coverUrl"/>
                        <div class="char-count" data-count-for="coverUrl"></div>
                    </div>

                    <div>
                        <label class="form-label" for="coverFile">${c.t("admin.courseForm.coverFile")}</label>
                        <input class="form-control"
                               type="file"
                               id="coverFile"
                               name="coverFile"
                               accept="image/jpeg,image/png,image/webp,.jpg,.jpeg,.png,.webp">
                        <div class="form-text">${c.t("admin.upload.keepExisting")}</div>
                    </div>
                </section>

                <section class="form-section">
                    <h2 class="form-section__title">${c.t("admin.products.field.pdf")}</h2>
                    <input type="hidden" name="fileUrl" value="${(productForm.fileUrl)!''}">
                    <div class="mt-2">
                        <input class="form-control<#if isFieldInvalid("productForm.fileUrl")> is-invalid</#if>"
                               type="file"
                               id="pdfFile"
                               name="pdfFile"
                               accept="application/pdf,.pdf"
                               aria-label="${c.t("admin.products.field.pdf")}">
                        <@fieldErrors "productForm.fileUrl"/>
                        <#if (productForm.fileUrl)?has_content>
                            <div class="form-text text-success fw-semibold">
                                <i class="bi bi-check-circle me-1"></i>${c.t("admin.products.pdfUploaded")} · ${c.t("admin.upload.keepExisting")}
                            </div>
                        <#else>
                            <div class="form-text">${c.t("admin.products.pdfHint")}</div>
                        </#if>
                    </div>
                </section>
            </div>
        </div>

        <div class="save-bar">
            <span class="save-bar__note" data-dirty-note data-dirty-text="${c.t("admin.saveBar.dirty")}">
                <i class="bi bi-check2-circle"></i> ${c.t("admin.saveBar.clean")}
            </span>
            <a href="/admin/products" class="btn btn-outline-primary">${c.t("admin.cancel")}</a>
            <button type="submit" class="btn btn-primary">
                <i class="bi bi-check-lg me-1"></i> ${c.t("admin.save")}
            </button>
        </div>
    </form>

</@a.admin>