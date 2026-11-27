package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.Product;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.ProductService;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final MarkdownService markdownService;

    @GetMapping("/products")
    public String products(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Product> productPage = productService.findPublishedPage(page);

        Map<String, String> cardTexts = new HashMap<>();
        for (Product product : productPage.getContent()) {
            cardTexts.put(String.valueOf(product.getId()), markdownService.toPlainText(product.getDescription()));
        }

        model.addAttribute("page", productPage);
        model.addAttribute("cardTexts", cardTexts);
        return "products";
    }
}