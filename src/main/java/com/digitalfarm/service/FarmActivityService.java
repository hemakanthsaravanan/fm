package com.digitalfarm.service;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.FarmActivity;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.repository.CropRepository;
import com.digitalfarm.repository.FarmActivityRepository;
import com.digitalfarm.repository.FarmRepository;
import com.digitalfarm.repository.FarmerRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Module 3: Farm Activity Recording.
 */
@Service
@Transactional
public class FarmActivityService {

    private final FarmActivityRepository farmActivityRepository;
    private final FarmerRepository farmerRepository;
    private final FarmRepository farmRepository;
    private final CropRepository cropRepository;

    public FarmActivityService(
            FarmActivityRepository farmActivityRepository,
            FarmerRepository farmerRepository,
            FarmRepository farmRepository,
            CropRepository cropRepository) {
        this.farmActivityRepository = farmActivityRepository;
        this.farmerRepository = farmerRepository;
        this.farmRepository = farmRepository;
        this.cropRepository = cropRepository;
    }

    @Transactional(readOnly = true)
    public List<FarmActivity> getAllActivities(
            String keyword,
            String activityType,
            String status,
            LocalDate activityDate,
            Long farmerId,
            Long farmId) {

        String cleanKeyword = keyword == null ? "" : keyword.trim();
        String cleanType = activityType == null ? "" : activityType.trim();
        String cleanStatus = status == null ? "" : status.trim();

        return farmActivityRepository.findByFilters(
                cleanKeyword, cleanType, cleanStatus, activityDate, farmerId, farmId);
    }

    @Transactional(readOnly = true)
    public FarmActivity getActivityById(Long id) {
        return farmActivityRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Farm activity not found with ID: " + id));
    }

    public FarmActivity saveActivity(FarmActivity activity) {
        normalizeFields(activity);

        if (activity.getFarmer() == null || activity.getFarmer().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farmer.");
        }
        if (activity.getFarm() == null || activity.getFarm().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farm.");
        }

        Farmer farmer = farmerRepository.findById(activity.getFarmer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farmer does not exist."));

        Farm farm = farmRepository.findWithFarmerById(activity.getFarm().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farm does not exist."));

        if (!farm.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "Selected farm \"" + farm.getFarmName() + "\" does not belong to farmer \"" + farmer.getFullName() + "\".");
        }

        activity.setFarmer(farmer);
        activity.setFarm(farm);

        if (activity.getCrop() != null && activity.getCrop().getId() != null) {
            Crop crop = cropRepository.findWithFarmById(activity.getCrop().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected crop does not exist."));
            if (!crop.getFarm().getId().equals(farm.getId())) {
                throw new IllegalArgumentException(
                        "Selected crop \"" + crop.getCropName() + "\" does not belong to farm \"" + farm.getFarmName() + "\".");
            }
            activity.setCrop(crop);
        } else {
            activity.setCrop(null);
        }

        if (activity.getStartTime() != null && activity.getEndTime() != null
                && activity.getEndTime().isBefore(activity.getStartTime())) {
            throw new IllegalArgumentException("End time cannot be earlier than start time.");
        }

        Optional<FarmActivity> duplicate =
                farmActivityRepository.findByFarm_IdAndActivityNameIgnoreCaseAndActivityDateAndStartTime(
                        farm.getId(), activity.getActivityName(), activity.getActivityDate(), activity.getStartTime());
        if (duplicate.isPresent()
                && (activity.getId() == null || !duplicate.get().getId().equals(activity.getId()))) {
            throw new IllegalArgumentException(
                    "An activity named \"" + activity.getActivityName() + "\" at " + activity.getStartTime()
                            + " on " + activity.getActivityDate() + " is already recorded for this farm.");
        }

        return farmActivityRepository.save(activity);
    }

    public void deleteActivity(Long id) {
        if (!farmActivityRepository.existsById(id)) {
            throw new IllegalArgumentException("Farm activity not found with ID: " + id);
        }
        farmActivityRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<FarmActivity> getActivitiesByFarmId(Long farmId) {
        return farmActivityRepository.findByFarm_IdOrderByActivityDateDescIdDesc(farmId);
    }

    @Transactional(readOnly = true)
    public long countActivities() {
        return farmActivityRepository.count();
    }

    private void normalizeFields(FarmActivity activity) {
        if (activity.getActivityName() != null) {
            activity.setActivityName(activity.getActivityName().trim());
        }
        if (activity.getEquipmentUsed() != null) {
            String trimmed = activity.getEquipmentUsed().trim();
            activity.setEquipmentUsed(trimmed.isEmpty() ? null : trimmed);
        }
        if (activity.getMaterialUsed() != null) {
            String trimmed = activity.getMaterialUsed().trim();
            activity.setMaterialUsed(trimmed.isEmpty() ? null : trimmed);
        }
        if (activity.getQuantityUnit() != null) {
            String trimmed = activity.getQuantityUnit().trim();
            activity.setQuantityUnit(trimmed.isEmpty() ? null : trimmed);
        }
        if (activity.getDescription() != null) {
            String trimmed = activity.getDescription().trim();
            activity.setDescription(trimmed.isEmpty() ? null : trimmed);
        }
        if (activity.getRemarks() != null) {
            String trimmed = activity.getRemarks().trim();
            activity.setRemarks(trimmed.isEmpty() ? null : trimmed);
        }
    }
}
