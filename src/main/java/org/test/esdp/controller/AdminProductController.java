package org.test.esdp.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.ProductForm;
import org.test.esdp.model.Product;
import org.test.esdp.service.AdminCourseService;
import org.test.esdp.service.FileStorageService;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProductService;

@Controller
@RequiredArgsConstructor
public class AdminProductController {

    private static final int PAGE_SIZE = 20;

    private final ProductService productService;
    private final AdminCourseService adminCourseService;
    private final MessageSourceAccessor messages;
    private final FileStorageService fileStorageService;
    private final MarkdownService markdownService;

    @GetMapping("/admin/products")
    public String products(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Product> productsPage = productService.getProducts(page, PAGE_SIZE);
        model.addAttribute("page", productsPage);
        model.addAttribute("products", productsPage.getContent());
        return "admin/products";
    }

    @PostMapping("/admin/products/{id}/publish")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        productService.togglePublish(id);
        redirectAttributes.addFlashAttribute("productMessage", messages.getMessage("admin.products.publishToggled"));
        return "redirect:/admin/products";
    }

    @GetMapping("/admin/products/new")
    public String newProduct(Model model) {
        model.addAttribute("productForm", new ProductForm());
        addFormData(model);
        return "admin/product-form";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        ProductForm form = productService.toForm(id);
        form.setDescription(toEditorHtml(form.getDescription()));
        model.addAttribute("productForm", form);
        model.addAttribute("productId", id);
        addFormData(model);
        return "admin/product-form";
    }

    @PostMapping("/admin/products")
    public String createProduct(
            @Valid @ModelAttribute("productForm") ProductForm productForm,
            BindingResult bindingResult,
            @RequestParam(value = "coverFile", required = false)
            MultipartFile coverFile,
            @RequestParam(value = "pdfFile", required = false)
            MultipartFile pdfFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            addFormData(model);
            return "admin/product-form";
        }

        String newCover = null;
        try {
            if (coverFile != null && !coverFile.isEmpty()) {
                newCover = "/uploads/" + fileStorageService.save(coverFile, "covers");
                productForm.setCoverUrl(newCover);
            }
            if (pdfFile != null && !pdfFile.isEmpty()) {
                productForm.setFileUrl(
                        fileStorageService.save(pdfFile, "products")
                );
            }
        } catch (ResponseStatusException ex) {
            fileStorageService.delete(newCover);
            bindingResult.reject("upload", ex.getReason());
            addFormData(model);
            return "admin/product-form";
        }

        productService.create(productForm);

        redirectAttributes.addFlashAttribute(
                "productMessage",
                messages.getMessage("admin.products.saved")
        );

        return "redirect:/admin/products";
    }

    @PostMapping("/admin/products/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("productForm") ProductForm productForm,
            BindingResult bindingResult,
            @RequestParam(value = "coverFile", required = false)
            MultipartFile coverFile,
            @RequestParam(value = "pdfFile", required = false)
            MultipartFile pdfFile,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("productId", id);
            addFormData(model);
            return "admin/product-form";
        }

        boolean hasNewCover = coverFile != null && !coverFile.isEmpty();
        boolean hasNewPdf = pdfFile != null && !pdfFile.isEmpty();
        String oldCover = null;
        String oldPdf = null;
        if (hasNewCover || hasNewPdf) {
            ProductForm current = productService.toForm(id);
            if (current != null) {
                oldCover = current.getCoverUrl();
                oldPdf = current.getFileUrl();
            }
        }

        String newCover = null;
        try {
            if (hasNewCover) {
                newCover = "/uploads/" + fileStorageService.save(coverFile, "covers");
                productForm.setCoverUrl(newCover);
            } else if (productForm.getCoverUrl() == null ||
                    productForm.getCoverUrl().isBlank()) {
                productForm.setCoverUrl(
                        productService.toForm(id).getCoverUrl()
                );
            }
            if (hasNewPdf) {
                productForm.setFileUrl(
                        fileStorageService.save(pdfFile, "products")
                );
            }
        } catch (ResponseStatusException ex) {
            fileStorageService.delete(newCover);
            bindingResult.reject("upload", ex.getReason());
            model.addAttribute("productId", id);
            addFormData(model);
            return "admin/product-form";
        }

        productService.update(id, productForm);

        if (hasNewCover) {
            fileStorageService.delete(oldCover);
        }
        if (hasNewPdf) {
            fileStorageService.delete(oldPdf);
        }

        redirectAttributes.addFlashAttribute(
                "productMessage",
                messages.getMessage("admin.products.saved")
        );

        return "redirect:/admin/products/" + id + "/edit";
    }

    private String toEditorHtml(String value) {
        return (value == null || value.isBlank()) ? value : markdownService.toHtml(value);
    }

    private void addFormData(Model model) {
        model.addAttribute("productTypes", Product.ProductType.values());
        model.addAttribute("currencies", adminCourseService.getCurrencies());
    }
}