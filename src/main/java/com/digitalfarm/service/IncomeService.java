package com.digitalfarm.service;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.entity.Income;
import com.digitalfarm.repository.CropRepository;
import com.digitalfarm.repository.FarmRepository;
import com.digitalfarm.repository.FarmerRepository;
import com.digitalfarm.repository.IncomeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for Income Management (Module 4 - Part B).
 */
@Service
@Transactional
public class IncomeService {

    public record CategoryTotal(String category, BigDecimal total) {
    }

    private final IncomeRepository incomeRepository;
    private final FarmerRepository farmerRepository;
    private final FarmRepository farmRepository;
    private final CropRepository cropRepository;

    public IncomeService(
            IncomeRepository incomeRepository,
            FarmerRepository farmerRepository,
            FarmRepository farmRepository,
            CropRepository cropRepository) {
        this.incomeRepository = incomeRepository;
        this.farmerRepository = farmerRepository;
        this.farmRepository = farmRepository;
        this.cropRepository = cropRepository;
    }

    @Transactional(readOnly = true)
    public List<Income> getAllIncomes(
            String keyword,
            String category,
            Long farmerId,
            Long farmId,
            LocalDate incomeDate) {
        String cleanKeyword = keyword == null ? "" : keyword.trim();
        String cleanCategory = category == null ? "" : category.trim();
        return incomeRepository.findByFilters(cleanKeyword, cleanCategory, farmerId, farmId, incomeDate);
    }

    @Transactional(readOnly = true)
    public Income getIncomeById(Long id) {
        return incomeRepository.findWithDetailsById(id)
                .orElseThrow(() -> new IllegalArgumentException("Income record not found with ID: " + id));
    }

    public Income saveIncome(Income income) {
        normalizeFields(income);

        if (income.getFarmer() == null || income.getFarmer().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farmer.");
        }
        if (income.getFarm() == null || income.getFarm().getId() == null) {
            throw new IllegalArgumentException("Please select a registered farm.");
        }
        if (income.getQuantitySold() == null || income.getQuantitySold().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Quantity sold must be greater than zero.");
        }
        if (income.getPricePerUnit() == null || income.getPricePerUnit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price per unit must be greater than zero.");
        }
        if (income.getTotalAmount() == null || income.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total income amount must be greater than zero.");
        }

        Farmer farmer = farmerRepository.findById(income.getFarmer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farmer does not exist."));

        Farm farm = farmRepository.findWithFarmerById(income.getFarm().getId())
                .orElseThrow(() -> new IllegalArgumentException("Selected farm does not exist."));

        if (!farm.getFarmer().getId().equals(farmer.getId())) {
            throw new IllegalArgumentException(
                    "Selected farm \"" + farm.getFarmName() + "\" does not belong to farmer \"" + farmer.getFullName() + "\".");
        }

        income.setFarmer(farmer);
        income.setFarm(farm);

        if (income.getRelatedCrop() != null && income.getRelatedCrop().getId() != null) {
            Crop crop = cropRepository.findWithFarmById(income.getRelatedCrop().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Selected crop does not exist."));
            if (!crop.getFarm().getId().equals(farm.getId())) {
                throw new IllegalArgumentException(
                        "Selected crop \"" + crop.getCropName() + "\" does not belong to farm \"" + farm.getFarmName() + "\".");
            }
            income.setRelatedCrop(crop);
        } else {
            income.setRelatedCrop(null);
        }

        return incomeRepository.save(income);
    }

    public void deleteIncome(Long id) {
        if (!incomeRepository.existsById(id)) {
            throw new IllegalArgumentException("Income record not found with ID: " + id);
        }
        incomeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public BigDecimal getTotalIncome() {
        BigDecimal total = incomeRepository.sumTotalIncome();
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public BigDecimal getMonthlyIncome(YearMonth month) {
        BigDecimal total = incomeRepository.sumIncomeBetween(month.atDay(1), month.atEndOfMonth());
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<CategoryTotal> getCategoryBreakdown() {
        return incomeRepository.sumByCategory().stream()
                .map(row -> new CategoryTotal((String) row[0], (BigDecimal) row[1]))
                .toList();
    }

    private void normalizeFields(Income income) {
        if (income.getIncomeTitle() != null) {
            income.setIncomeTitle(income.getIncomeTitle().trim());
        }
        if (income.getProductName() != null) {
            income.setProductName(income.getProductName().trim());
        }
        if (income.getQuantityUnit() != null) {
            income.setQuantityUnit(income.getQuantityUnit().trim());
        }
        if (income.getBuyerName() != null) {
            String trimmed = income.getBuyerName().trim();
            income.setBuyerName(trimmed.isEmpty() ? null : trimmed);
        }
        if (income.getDescription() != null) {
            String trimmed = income.getDescription().trim();
            income.setDescription(trimmed.isEmpty() ? null : trimmed);
        }
        if (income.getRemarks() != null) {
            String trimmed = income.getRemarks().trim();
            income.setRemarks(trimmed.isEmpty() ? null : trimmed);
        }
    }
}
