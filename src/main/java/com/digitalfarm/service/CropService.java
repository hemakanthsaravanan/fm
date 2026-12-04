package com.digitalfarm.service;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.repository.CropRepository;
import com.digitalfarm.repository.FarmRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Crop Management (Module 2 - Part B).
 */
@Service
@Transactional
public class CropService {

    private final CropRepository cropRepository;
    private final FarmRepository farmRepository;

    public CropService(CropRepository cropRepository, FarmRepository farmRepository) {
        this.cropRepository = cropRepository;
        this.farmRepository = farmRepository;
    }

    @Transactional(readOnly = true)
    public List<Crop> getAllCrops(String keyword, String season, String status) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        String cleanSeason = season == null ? "" : season.trim();
        String cleanStatus = status == null ? "" : status.trim();
        return cropRepository.findByFilters(cleanKeyword, cleanSeason, cleanStatus);
    }

    @Transactional(readOnly = true)
    public List<Crop> getCropsByFarmId(Long farmId) {
        return cropRepository.findByFarm_IdOrderByIdDesc(farmId);
    }

    @Transactional(readOnly = true)
    public Crop getCropById(Long id) {
        return cropRepository.findWithFarmById(id)
                .orElseThrow(() -> new IllegalArgumentException("Crop not found with ID: " + id));
    }

    public Crop saveCrop(Crop crop) {
        normalizeCropFields(crop);

        if (crop.getFarm() == null || crop.getFarm().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farm.");
        }

        Farm farm = farmRepository.findById(crop.getFarm().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farm does not exist."));
        crop.setFarm(farm);

        if (crop.getSowingDate() != null && crop.getExpectedHarvestDate() != null
                && crop.getExpectedHarvestDate().isBefore(crop.getSowingDate())) {
            throw new IllegalArgumentException("Expected harvest date cannot be before the sowing date.");
        }

        if (crop.getSowingDate() != null && crop.getActualHarvestDate() != null
                && crop.getActualHarvestDate().isBefore(crop.getSowingDate())) {
            throw new IllegalArgumentException("Actual harvest date cannot be before the sowing date.");
        }

        Optional<Crop> duplicate = cropRepository.findByFarm_IdAndCropNameIgnoreCaseAndSeasonIgnoreCaseAndSowingDate(
                farm.getId(), crop.getCropName(), crop.getSeason(), crop.getSowingDate());
        if (duplicate.isPresent()
                && (crop.getId() == null || !duplicate.get().getId().equals(crop.getId()))) {
            throw new IllegalArgumentException(
                    "Crop \"" + crop.getCropName() + "\" for " + crop.getSeason()
                            + " season on " + crop.getSowingDate() + " is already registered for this farm.");
        }

        return cropRepository.save(crop);
    }

    public void deleteCrop(Long id) {
        if (!cropRepository.existsById(id)) {
            throw new IllegalArgumentException("Crop not found with ID: " + id);
        }
        cropRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countCrops() {
        return cropRepository.count();
    }

    private void normalizeCropFields(Crop crop) {
        if (crop.getCropName() != null) {
            crop.setCropName(crop.getCropName().trim());
        }
        if (crop.getCropCategory() != null) {
            crop.setCropCategory(crop.getCropCategory().trim());
        }
        if (crop.getCropVariety() != null) {
            crop.setCropVariety(crop.getCropVariety().trim());
        }
        if (crop.getExpectedYieldUnit() != null) {
            crop.setExpectedYieldUnit(crop.getExpectedYieldUnit().trim());
        }
    }
}
