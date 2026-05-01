package com.example.demo.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;

public class ProductRequest {

    @NotBlank(message = "Khmer name is required")
    @Size(max = 50, message = "Khmer name cannot exceed 50 characters")
    @Pattern(regexp = "^[\\u1780-\\u17FF\\s]+$", message = "Khmer name must contain only Khmer characters")
    private String nameKh;

    @NotBlank(message = "English name is required")
    @Size(max = 50, message = "English name cannot exceed 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9\\s]+$", message = "English name must contain only English letters and numbers")
    private String nameEn;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;

    @NotNull(message = "Active status is required")
    private Boolean isActive;

    @NotNull(message = "Created date is required")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate createdDate;

    // Getters and Setters
    public String getNameKh() { return nameKh; }
    public void setNameKh(String nameKh) { this.nameKh = nameKh; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public LocalDate getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDate createdDate) { this.createdDate = createdDate; }
}