package com.digitalfarm.service;

import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.repository.CropRepository;
import com.digitalfarm.repository.FarmRepository;
import com.digitalfarm.repository.FarmerRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Farm Management (Module 2 - Part A).
 */
@Service
@Transactional
public class FarmService {

    private final FarmRepository farmRepository;
    private final FarmerRepository farmerRepository;
    private final CropRepository cropRepository;

    public FarmService(
            FarmRepository farmRepository,
            FarmerRepository farmerRepository,
            CropRepository cropRepository) {
        this.farmRepository = farmRepository;
        this.farmerRepository = farmerRepository;
        this.cropRepository = cropRepository;
    }

    @Transactional(readOnly = true)
    public List<Farm> getAllFarms(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return farmRepository.findAllByOrderByIdDesc();
        }
        String term = keyword.trim();
        return farmRepository.findByFarmNameContainingIgnoreCaseOrFarmer_FullNameContainingIgnoreCaseOrderByIdDesc(
                term, term);
    }

    @Transactional(readOnly = true)
    public Farm getFarmById(Long id) {
        return farmRepository.findWithFarmerById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farm not found with ID: " + id));
    }

    public Farm saveFarm(Farm farm) {
        normalizeFarmFields(farm);

        if (farm.getFarmer() == null || farm.getFarmer().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farmer.");
        }

        Farmer farmer = farmerRepository.findById(farm.getFarmer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farmer does not exist."));
        farm.setFarmer(farmer);

        Optional<Farm> duplicate = farmRepository.findByFarmNameIgnoreCaseAndFarmer_Id(
                farm.getFarmName(), farmer.getId());
        if (duplicate.isPresent()
                && (farm.getId() == null || !duplicate.get().getId().equals(farm.getId()))) {
            throw new IllegalArgumentException(
                    "Farmer \"" + farmer.getFullName() + "\" already has a farm named \"" + farm.getFarmName() + "\".");
        }

        if (farm.getRegistrationDate() == null) {
            farm.setRegistrationDate(LocalDate.now());
        }

        if ((farm.getLatitude() != null && farm.getLongitude() == null)
                || (farm.getLatitude() == null && farm.getLongitude() != null)) {
            throw new IllegalArgumentException("Please provide both latitude and longitude, or leave both empty.");
        }
        if (farm.getLatitude() != null && (farm.getLatitude() < -90.0 || farm.getLatitude() > 90.0)) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        if (farm.getLongitude() != null && (farm.getLongitude() < -180.0 || farm.getLongitude() > 180.0)) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }

        return farmRepository.save(farm);
    }

    public void deleteFarm(Long id) {
        if (!farmRepository.existsById(id)) {
            throw new IllegalArgumentException("Farm not found with ID: " + id);
        }
        if (cropRepository.existsByFarm_Id(id)) {
            throw new IllegalArgumentException(
                    "Cannot delete farm because it has registered crops. Please delete its crops first.");
        }
        farmRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Farm> getFarmsByFarmerId(Long farmerId) {
        return farmRepository.findByFarmer_IdOrderByFarmNameAsc(farmerId);
    }

    @Transactional(readOnly = true)
    public long countFarms() {
        return farmRepository.count();
    }

    private void normalizeFarmFields(Farm farm) {
        if (farm.getFarmName() != null) {
            farm.setFarmName(farm.getFarmName().trim());
        }
        if (farm.getLocation() != null) {
            farm.setLocation(farm.getLocation().trim());
        }
        if (farm.getVillage() != null) {
            farm.setVillage(farm.getVillage().trim());
        }
        if (farm.getDistrict() != null) {
            farm.setDistrict(farm.getDistrict().trim());
        }
        if (farm.getState() != null) {
            farm.setState(farm.getState().trim());
        }
        if (farm.getSoilType() != null) {
            farm.setSoilType(farm.getSoilType().trim());
        }
        if (farm.getIrrigationType() != null) {
            farm.setIrrigationType(farm.getIrrigationType().trim());
        }
        if (farm.getWaterSource() != null) {
            farm.setWaterSource(farm.getWaterSource().trim());
        }
        if (farm.getDescription() != null) {
            String trimmedDesc = farm.getDescription().trim();
            farm.setDescription(trimmedDesc.isEmpty() ? null : trimmedDesc);
        }
    }
}
