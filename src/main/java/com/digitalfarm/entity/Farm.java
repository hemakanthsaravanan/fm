package com.digitalfarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * JPA entity representing a registered farm linked to a Farmer (Module 2).
 */
@Entity
@Table(name = "farms")
public class Farm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Farm name is required.")
    @Size(max = 120, message = "Farm name must not exceed 120 characters.")
    @Column(nullable = false, length = 120)
    private String farmName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @NotBlank(message = "Farm location is required.")
    @Size(max = 150, message = "Farm location must not exceed 150 characters.")
    @Column(nullable = false, length = 150)
    private String location;

    @NotBlank(message = "Village is required.")
    @Size(max = 100, message = "Village must not exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String village;

    @NotBlank(message = "District is required.")
    @Size(max = 100, message = "District must not exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String district;

    @NotBlank(message = "State is required.")
    @Size(max = 100, message = "State must not exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String state;

    @NotNull(message = "Total land area is required.")
    @DecimalMin(value = "0.01", message = "Total land area must be greater than 0.")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalLandArea;

    @NotBlank(message = "Land area unit is required.")
    @Size(max = 20, message = "Land area unit must not exceed 20 characters.")
    @Column(nullable = false, length = 20)
    private String landAreaUnit;

    @NotBlank(message = "Soil type is required.")
    @Size(max = 80, message = "Soil type must not exceed 80 characters.")
    @Column(nullable = false, length = 80)
    private String soilType;

    @NotBlank(message = "Irrigation type is required.")
    @Size(max = 80, message = "Irrigation type must not exceed 80 characters.")
    @Column(nullable = false, length = 80)
    private String irrigationType;

    @NotBlank(message = "Water source is required.")
    @Size(max = 100, message = "Water source must not exceed 100 characters.")
    @Column(nullable = false, length = 100)
    private String waterSource;

    @Size(max = 500, message = "Description must not exceed 500 characters.")
    @Column(length = 500)
    private String description;

    @NotNull(message = "Registration date is required.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(nullable = false)
    private LocalDate registrationDate = LocalDate.now();

    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90.")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90.")
    @Column
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180.")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180.")
    @Column
    private Double longitude;

    @PrePersist
    protected void onCreate() {
        if (this.registrationDate == null) {
            this.registrationDate = LocalDate.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFarmName() {
        return farmName;
    }

    public void setFarmName(String farmName) {
        this.farmName = farmName;
    }

    public Farmer getFarmer() {
        return farmer;
    }

    public void setFarmer(Farmer farmer) {
        this.farmer = farmer;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getVillage() {
        return village;
    }

    public void setVillage(String village) {
        this.village = village;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public BigDecimal getTotalLandArea() {
        return totalLandArea;
    }

    public void setTotalLandArea(BigDecimal totalLandArea) {
        this.totalLandArea = totalLandArea;
    }

    public String getLandAreaUnit() {
        return landAreaUnit;
    }

    public void setLandAreaUnit(String landAreaUnit) {
        this.landAreaUnit = landAreaUnit;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getIrrigationType() {
        return irrigationType;
    }

    public void setIrrigationType(String irrigationType) {
        this.irrigationType = irrigationType;
    }

    public String getWaterSource() {
        return waterSource;
    }

    public void setWaterSource(String waterSource) {
        this.waterSource = waterSource;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
