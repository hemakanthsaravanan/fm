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
 * JPA entity representing a crop planted/planned on a Farm (Module 2 - Part B).
 */
@Entity
@Table(name = "crops")
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    @NotBlank(message = "Crop name is required.")
    @Size(max = 100, message = "Crop name must not exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String cropName;

    @NotBlank(message = "Crop category is required.")
    @Size(max = 80, message = "Crop category must not exceed 80 characters.")
    @Column(nullable = false, length = 80)
    private String cropCategory;

    @NotBlank(message = "Crop variety is required.")
    @Size(max = 100, message = "Crop variety must not exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String cropVariety;

    @NotBlank(message = "Season is required.")
    @Size(max = 30, message = "Season must not exceed 30 characters.")
    @Column(nullable = false, length = 30)
    private String season;

    @NotNull(message = "Sowing date is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate sowingDate;

    @NotNull(message = "Expected harvest date is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate expectedHarvestDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate actualHarvestDate;

    @NotNull(message = "Cultivated area is required.")
    @DecimalMin(value = "0.01", message = "Cultivated area must be greater than 0.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cultivatedArea;

    @NotBlank(message = "Area unit is required.")
    @Size(max = 20, message = "Area unit must not exceed 20 characters.")
    @Column(nullable = false, length = 20)
    private String areaUnit;

    @NotNull(message = "Seed quantity is required.")
    @DecimalMin(value = "0.01", message = "Seed quantity must be greater than 0.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal seedQuantity;

    @NotNull(message = "Expected yield is required.")
    @DecimalMin(value = "0.01", message = "Expected yield must be greater than 0.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal expectedYield;

    @NotBlank(message = "Expected yield unit is required.")
    @Size(max = 30, message = "Expected yield unit must not exceed 30 characters.")
    @Column(nullable = false, length = 30)
    private String expectedYieldUnit;

    @NotBlank(message = "Crop status is required.")
    @Size(max = 30, message = "Crop status must not exceed 30 characters.")
    @Column(nullable = false, length = 30)
    private String cropStatus;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Farm getFarm() {
        return farm;
    }

    public void setFarm(Farm farm) {
        this.farm = farm;
    }

    public String getCropName() {
        return cropName;
    }

    public void setCropName(String cropName) {
        this.cropName = cropName;
    }

    public String getCropCategory() {
        return cropCategory;
    }

    public void setCropCategory(String cropCategory) {
        this.cropCategory = cropCategory;
    }

    public String getCropVariety() {
        return cropVariety;
    }

    public void setCropVariety(String cropVariety) {
        this.cropVariety = cropVariety;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public LocalDate getSowingDate() {
        return sowingDate;
    }

    public void setSowingDate(LocalDate sowingDate) {
        this.sowingDate = sowingDate;
    }

    public LocalDate getExpectedHarvestDate() {
        return expectedHarvestDate;
    }

    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) {
        this.expectedHarvestDate = expectedHarvestDate;
    }

    public LocalDate getActualHarvestDate() {
        return actualHarvestDate;
    }

    public void setActualHarvestDate(LocalDate actualHarvestDate) {
        this.actualHarvestDate = actualHarvestDate;
    }

    public BigDecimal getCultivatedArea() {
        return cultivatedArea;
    }

    public void setCultivatedArea(BigDecimal cultivatedArea) {
        this.cultivatedArea = cultivatedArea;
    }

    public String getAreaUnit() {
        return areaUnit;
    }

    public void setAreaUnit(String areaUnit) {
        this.areaUnit = areaUnit;
    }

    public BigDecimal getSeedQuantity() {
        return seedQuantity;
    }

    public void setSeedQuantity(BigDecimal seedQuantity) {
        this.seedQuantity = seedQuantity;
    }

    public BigDecimal getExpectedYield() {
        return expectedYield;
    }

    public void setExpectedYield(BigDecimal expectedYield) {
        this.expectedYield = expectedYield;
    }

    public String getExpectedYieldUnit() {
        return expectedYieldUnit;
    }

    public void setExpectedYieldUnit(String expectedYieldUnit) {
        this.expectedYieldUnit = expectedYieldUnit;
    }

    public String getCropStatus() {
        return cropStatus;
    }

    public void setCropStatus(String cropStatus) {
        this.cropStatus = cropStatus;
    }
}
