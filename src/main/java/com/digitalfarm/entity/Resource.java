package com.digitalfarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * JPA entity representing an agricultural resource and its stock level (Module 5).
 */
@Entity
@Table(name = "resources")
public class Resource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Resource name is required.")
    @Size(max = 120, message = "Resource name must not exceed 120 characters.")
    @Column(nullable = false, length = 120)
    private String resourceName;

    @NotBlank(message = "Resource category is required.")
    @Size(max = 60, message = "Resource category must not exceed 60 characters.")
    @Column(nullable = false, length = 60)
    private String resourceCategory;

    @NotBlank(message = "Resource type is required.")
    @Size(max = 80, message = "Resource type must not exceed 80 characters.")
    @Column(nullable = false, length = 80)
    private String resourceType;

    @NotNull(message = "Quantity is required.")
    @DecimalMin(value = "0.00", message = "Quantity cannot be negative.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity;

    @NotNull(message = "Low-stock threshold is required.")
    @DecimalMin(value = "0.00", message = "Low-stock threshold cannot be negative.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal minimumStockLevel = new BigDecimal("10.00");

    @NotBlank(message = "Unit is required.")
    @Size(max = 30, message = "Unit must not exceed 30 characters.")
    @Column(nullable = false, length = 30)
    private String unit;

    @NotNull(message = "Purchase date is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate purchaseDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expiryDate;

    @NotNull(message = "Purchase price is required.")
    @DecimalMin(value = "0.00", message = "Purchase price cannot be negative.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @NotBlank(message = "Supplier name is required.")
    @Size(max = 120, message = "Supplier name must not exceed 120 characters.")
    @Column(nullable = false, length = 120)
    private String supplierName;

    @Size(max = 500, message = "Description must not exceed 500 characters.")
    @Column(length = 500)
    private String description;

    public boolean isLowStock() {
        return quantity != null
                && minimumStockLevel != null
                && quantity.compareTo(minimumStockLevel) <= 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getResourceCategory() {
        return resourceCategory;
    }

    public void setResourceCategory(String resourceCategory) {
        this.resourceCategory = resourceCategory;
    }

    public String getResourceType() {
        return resourceType;
    }

    public void setResourceType(String resourceType) {
        this.resourceType = resourceType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(BigDecimal minimumStockLevel) {
        this.minimumStockLevel = minimumStockLevel;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
