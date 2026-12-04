package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.test.esdp.model.Product;
import org.test.esdp.model.User;
import org.test.esdp.service.MarkdownService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.ProductService;
import org.test.esdp.service.UserService;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final MarkdownService markdownService;
    private final OrderService orderService;
    private final UserService userService;

    @GetMapping("/products")
    public String products(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String type,
            Model model
    ) {
        Product.ProductType currentType = parseType(type);
        Page<Product> productPage = productService.findPublishedPage(currentType, page);

        Map<String, String> cardTexts = new HashMap<>();
        for (Product product : productPage.getContent()) {
            cardTexts.put(String.valueOf(product.getId()), markdownService.toPlainText(product.getDescription()));
        }

        model.addAttribute("page", productPage);
        model.addAttribute("cardTexts", cardTexts);
        model.addAttribute("types", Product.ProductType.values());
        if (currentType != null) {
            model.addAttribute("type", currentType.name());
        }
        return "products";
    }

    @GetMapping("/products/{id}")
    public String product(@PathVariable Long id, Authentication authentication, Model model) {
        Product product = productService.getPublished(id);

        boolean owned = false;
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            User user = userService.getByEmail(authentication.getName());
            owned = orderService.hasPaidProduct(user, id);
        }

        model.addAttribute("product", product);
        model.addAttribute("descriptionHtml", markdownService.toHtml(product.getDescription()));
        model.addAttribute("owned", owned);
        model.addAttribute("hasFile", product.getFileUrl() != null && !product.getFileUrl().isBlank());
        return "product";
    }

    private Product.ProductType parseType(String type) {
        if (type == null) {
            return null;
        }
        for (Product.ProductType value : Product.ProductType.values()) {
            if (value.name().equals(type)) {
                return value;
            }
        }
        return null;
    }
}