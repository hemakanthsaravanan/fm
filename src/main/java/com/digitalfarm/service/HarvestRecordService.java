package com.digitalfarm.service;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.HarvestRecord;
import com.digitalfarm.repository.CropRepository;
import com.digitalfarm.repository.FarmRepository;
import com.digitalfarm.repository.HarvestRecordRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Yield and Harvest Records (Module 6).
 */
@Service
@Transactional
public class HarvestRecordService {

    private final HarvestRecordRepository harvestRecordRepository;
    private final FarmRepository farmRepository;
    private final CropRepository cropRepository;

    public HarvestRecordService(
            HarvestRecordRepository harvestRecordRepository,
            FarmRepository farmRepository,
            CropRepository cropRepository) {
        this.harvestRecordRepository = harvestRecordRepository;
        this.farmRepository = farmRepository;
        this.cropRepository = cropRepository;
    }

    @Transactional(readOnly = true)
    public List<HarvestRecord> getAllHarvests(
            String keyword,
            Long farmId,
            LocalDate startDate,
            LocalDate endDate) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        return harvestRecordRepository.findByFilters(cleanKeyword, farmId, startDate, endDate);
    }

    @Transactional(readOnly = true)
    public HarvestRecord getHarvestById(Long id) {
        return harvestRecordRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Harvest record not found with ID: " + id));
    }

    public HarvestRecord saveHarvest(HarvestRecord record) {
        if (record.getRemarks() != null) {
            String trimmed = record.getRemarks().trim();
            record.setRemarks(trimmed.isEmpty() ? null : trimmed);
        }
        if (record.getUnit() != null) {
            record.setUnit(record.getUnit().trim());
        }

        if (record.getFarm() == null || record.getFarm().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farm.");
        }
        if (record.getCrop() == null || record.getCrop().getId() == null) {
            throw new IllegalArgumentException("Please select a registered crop.");
        }
        if (record.getHarvestQuantity() == null || record.getHarvestQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Harvest quantity must be greater than zero.");
        }

        Farm farm = farmRepository.findWithFarmerById(record.getFarm().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farm does not exist."));
        Crop crop = cropRepository.findWithFarmById(record.getCrop().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected crop does not exist."));

        if (!crop.getFarm().getId().equals(farm.getId())) {
            throw new IllegalArgumentException(
                    "Selected crop \"" + crop.getCropName() + "\" does not belong to farm \"" + farm.getFarmName() + "\".");
        }

        record.setFarm(farm);
        record.setCrop(crop);

        return harvestRecordRepository.save(record);
    }

    public void deleteHarvest(Long id) {
        if (!harvestRecordRepository.existsById(id)) {
            throw new IllegalArgumentException("Harvest record not found with ID: " + id);
        }
        harvestRecordRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public long countHarvests() {
        return harvestRecordRepository.count();
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalHarvestQuantity() {
        BigDecimal total = harvestRecordRepository.sumTotalHarvestQuantity();
        return total != null ? total : BigDecimal.ZERO;
    }
}
