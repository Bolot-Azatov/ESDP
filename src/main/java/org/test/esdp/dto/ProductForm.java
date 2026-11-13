package org.test.esdp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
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

    @NotNull(message = "{admin.validation.price.required}")
    @DecimalMin(value = "0", message = "{admin.validation.price.min}")
    private BigDecimal price;

    @NotBlank(message = "{admin.validation.currency.required}")
    @Pattern(regexp = "KGS|RUB|USD", message = "{admin.validation.currency.pattern}")
    private String currency = "KGS";

    private Boolean isPublished = false;

    @Min(value = 0, message = "{admin.validation.sortOrder.min}")
    private Integer sortOrder = 0;
}
