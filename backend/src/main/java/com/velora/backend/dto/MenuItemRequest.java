package com.velora.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class MenuItemRequest {

    @NotBlank(message = "Menu item name is required")
    @Size(max = 100)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal price;

    @Size(max = 500)
    private String imageUrl;

    @NotNull(message = "Category is required")
    @Positive(message = "Invalid category ID")
    private Long categoryId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    
    private Boolean available;
    public Boolean getAvailable() {
    return available;
    }

    public void setAvailable(Boolean available) {
    this.available = available;
    }
}
