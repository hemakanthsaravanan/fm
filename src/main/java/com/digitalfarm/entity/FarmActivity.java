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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * JPA entity representing a recorded farm activity (Module 3).
 */
@Entity
@Table(name = "farm_activities")
public class FarmActivity {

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
    private Crop crop;

    @NotBlank(message = "Activity name is required.")
    @Size(max = 120, message = "Activity name must not exceed 120 characters.")
    @Column(nullable = false, length = 120)
    private String activityName;

    @NotBlank(message = "Activity type is required.")
    @Size(max = 60, message = "Activity type must not exceed 60 characters.")
    @Column(nullable = false, length = 60)
    private String activityType;

    @NotNull(message = "Activity date is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate activityDate;

    @NotNull(message = "Start time is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    @Column(nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    @Column(nullable = false)
    private LocalTime endTime;

    @NotNull(message = "Labour count is required.")
    @Min(value = 0, message = "Labour count cannot be negative.")
    @Column(nullable = false)
    private Integer labourCount;

    @Size(max = 150, message = "Equipment used must not exceed 150 characters.")
    @Column(length = 150)
    private String equipmentUsed;

    @Size(max = 150, message = "Material used must not exceed 150 characters.")
    @Column(length = 150)
    private String materialUsed;

    @DecimalMin(value = "0.00", message = "Material quantity cannot be negative.")
    @Column(precision = 10, scale = 2)
    private BigDecimal materialQuantity;

    @Size(max = 30, message = "Quantity unit must not exceed 30 characters.")
    @Column(length = 30)
    private String quantityUnit;

    @NotNull(message = "Activity cost is required.")
    @DecimalMin(value = "0.00", message = "Activity cost cannot be negative.")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal activityCost;

    @Size(max = 500, message = "Activity description must not exceed 500 characters.")
    @Column(length = 500)
    private String description;

    @NotBlank(message = "Activity status is required.")
    @Size(max = 30, message = "Activity status must not exceed 30 characters.")
    @Column(nullable = false, length = 30)
    private String activityStatus;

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

    public Crop getCrop() {
        return crop;
    }

    public void setCrop(Crop crop) {
        this.crop = crop;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getActivityType() {
        return activityType;
    }

    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }

    public LocalDate getActivityDate() {
        return activityDate;
    }

    public void setActivityDate(LocalDate activityDate) {
        this.activityDate = activityDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Integer getLabourCount() {
        return labourCount;
    }

    public void setLabourCount(Integer labourCount) {
        this.labourCount = labourCount;
    }

    public String getEquipmentUsed() {
        return equipmentUsed;
    }

    public void setEquipmentUsed(String equipmentUsed) {
        this.equipmentUsed = equipmentUsed;
    }

    public String getMaterialUsed() {
        return materialUsed;
    }

    public void setMaterialUsed(String materialUsed) {
        this.materialUsed = materialUsed;
    }

    public BigDecimal getMaterialQuantity() {
        return materialQuantity;
    }

    public void setMaterialQuantity(BigDecimal materialQuantity) {
        this.materialQuantity = materialQuantity;
    }

    public String getQuantityUnit() {
        return quantityUnit;
    }

    public void setQuantityUnit(String quantityUnit) {
        this.quantityUnit = quantityUnit;
    }

    public BigDecimal getActivityCost() {
        return activityCost;
    }

    public void setActivityCost(BigDecimal activityCost) {
        this.activityCost = activityCost;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getActivityStatus() {
        return activityStatus;
    }

    public void setActivityStatus(String activityStatus) {
        this.activityStatus = activityStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
