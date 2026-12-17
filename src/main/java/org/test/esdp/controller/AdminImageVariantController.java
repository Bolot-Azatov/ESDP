package org.test.esdp.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.test.esdp.dto.ImageVariantResult;
import org.test.esdp.service.ImageVariantService;

@Controller
@RequiredArgsConstructor
public class AdminImageVariantController {

    private final ImageVariantService imageVariantService;
    private final MessageSourceAccessor messages;

    @PostMapping("/admin/image-variants")
    public String createVariants(RedirectAttributes redirectAttributes) {
        ImageVariantResult result = imageVariantService.createMissingVariants();
        redirectAttributes.addFlashAttribute("variantsMessage",
                messages.getMessage("admin.dashboard.variants.done",
                        new Object[]{String.valueOf(result.getChecked()), String.valueOf(result.getCreated())}));
        return "redirect:/admin";
    }
}
