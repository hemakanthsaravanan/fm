package com.digitalfarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * JPA entity representing a farm income record (Module 4 - Part B).
 */
@Entity
@Table(name = "incomes")
public class Income {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "crop_id", nullable = true)
    private Crop relatedCrop;

    @NotBlank(message = "Income title is required.")
    @Size(max = 120, message = "Income title must not exceed 120 characters.")
    @Column(nullable = false, length = 120)
    private String incomeTitle;

    @NotBlank(message = "Income category is required.")
    @Size(max = 60, message = "Income category must not exceed 60 characters.")
    @Column(nullable = false, length = 60)
    private String incomeCategory;

    @NotNull(message = "Income date is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate incomeDate;

    @NotBlank(message = "Crop / product name is required.")
    @Size(max = 120, message = "Product name must not exceed 120 characters.")
    @Column(nullable = false, length = 120)
    private String productName;

    @NotNull(message = "Quantity sold is required.")
    @DecimalMin(value = "0.01", message = "Quantity sold must be greater than 0.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantitySold;

    @NotBlank(message = "Quantity unit is required.")
    @Size(max = 30, message = "Quantity unit must not exceed 30 characters.")
    @Column(nullable = false, length = 30)
    private String quantityUnit;

    @NotNull(message = "Price per unit is required.")
    @DecimalMin(value = "0.01", message = "Price per unit must be greater than 0.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerUnit;

    @NotNull(message = "Total income amount is required.")
    @DecimalMin(value = "0.01", message = "Total income amount must be greater than 0.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Size(max = 120, message = "Buyer name must not exceed 120 characters.")
    @Column(length = 120)
    private String buyerName;

    @NotBlank(message = "Payment method is required.")
    @Size(max = 40, message = "Payment method must not exceed 40 characters.")
    @Column(nullable = false, length = 40)
    private String paymentMethod;

    @Size(max = 500, message = "Description must not exceed 500 characters.")
    @Column(length = 500)
    private String description;

    @Size(max = 500, message = "Remarks must not exceed 500 characters.")
    @Column(length = 500)
    private String remarks;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }

    public Farm getFarm() {
        return farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public Crop getRelatedCrop() {
        return relatedCrop;
    }

    public void setRelatedCrop(Crop relatedCrop) {
        this.relatedCrop = relatedCrop;
    }

    public String getIncomeTitle() {
        return incomeTitle;
    }

    public void setIncomeTitle(String incomeTitle) {
        this.incomeTitle = incomeTitle;
    }

    public String getIncomeCategory() {
        return incomeCategory;
    }

    public void setIncomeCategory(String incomeCategory) {
        this.incomeCategory = incomeCategory;
    }

    public LocalDate getIncomeDate() {
        return incomeDate;
    }

    public void setIncomeDate(LocalDate incomeDate) {
        this.incomeDate = incomeDate;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getQuantitySold() {
        return quantitySold;
    }

    public void setQuantitySold(BigDecimal quantitySold) {
        this.quantitySold = quantitySold;
    }

    public String getQuantityUnit() {
        return quantityUnit;
    }

    public void setQuantityUnit(String quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
