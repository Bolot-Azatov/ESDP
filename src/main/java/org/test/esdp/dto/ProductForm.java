package org.test.esdp.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.test.esdp.model.Product;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
public class ProductForm {

    @NotBlank(message = "{admin.validation.product.title.required}")
    @Size(max = 255, message = "{admin.validation.title.size}")
    private String title;

    @NotNull(message = "{admin.validation.product.type.required}")
    private Product.ProductType productType;

    @Size(max = 5000, message = "{admin.validation.product.description.size}")
    private String description;

    @Size(max = 255, message = "{admin.validation.cover.size}")
    private String coverUrl;

    @Size(max = 255, message = "{admin.validation.file.size}")
    private String fileUrl;

    @NotNull(message = "{admin.validation.price.required}")
    @DecimalMin(value = "0", message = "{admin.validation.price.min}")
    @Digits(integer = 8, fraction = 2, message = "{admin.validation.price.digits}")
    private BigDecimal price;

    @NotBlank(message = "{admin.validation.currency.required}")
    @Pattern(regexp = "KGS|RUB|USD", message = "{admin.validation.currency.pattern}")
    private String currency = "KGS";

    private Boolean isPublished = false;

    @Min(value = 0, message = "{admin.validation.sortOrder.min}")
    private Integer sortOrder = 0;
}
