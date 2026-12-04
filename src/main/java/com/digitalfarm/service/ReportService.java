package com.digitalfarm.service;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Expense;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.FarmActivity;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.entity.HarvestRecord;
import com.digitalfarm.entity.Income;
import com.digitalfarm.entity.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Aggregates data across Modules 1–6 for Reports, Analytics, Charts, and CSV exports.
 */
@Service
@Transactional(readOnly = true)
public class ReportService {

    public record FarmerReportRow(Farmer farmer, int farmCount, String farmNames) {
    }

    public record CategorySummary(String category, BigDecimal total) {
    }

    private final FarmerService farmerService;
    private final FarmService farmService;
    private final CropService cropService;
    private final FarmActivityService farmActivityService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final ResourceService resourceService;
    private final HarvestRecordService harvestRecordService;

    public ReportService(
            FarmerService farmerService,
            FarmService farmService,
            CropService cropService,
            FarmActivityService farmActivityService,
            ExpenseService expenseService,
            IncomeService incomeService,
            ResourceService resourceService,
            HarvestRecordService harvestRecordService) {
        this.farmerService = farmerService;
        this.farmService = farmService;
        this.cropService = cropService;
        this.farmActivityService = farmActivityService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
        this.resourceService = resourceService;
        this.harvestRecordService = harvestRecordService;
    }

    public List<FarmerReportRow> getFarmerReport(String keyword) {
        List<Farmer> farmers = farmerService.getAllFarmers(keyword);
        List<Farm> allFarms = farmService.getAllFarms(null);
        Map<Long, List<Farm>> farmsByFarmer = allFarms.stream()
                .collect(Collectors.groupingBy(f -> f.getFarmer().getId()));

        return farmers.stream()
                .map(farmer -> {
                    List<Farm> owned = farmsByFarmer.getOrDefault(farmer.getId(), List.of());
                    String names = owned.isEmpty()
                            ? "None"
                            : owned.stream().map(Farm::getFarmName).collect(Collectors.joining(", "));
                    return new FarmerReportRow(farmer, owned.size(), names);
                })
                .toList();
    }

    public List<Crop> getCropReport(String keyword, String status) {
        return cropService.getAllCrops(keyword, null, status);
    }

    public Map<String, Long> getCropStatusSummary() {
        List<Crop> allCrops = cropService.getAllCrops(null, null, null);
        Map<String, Long> summary = new LinkedHashMap<>();
        summary.put("Planned", allCrops.stream().filter(c -> "Planned".equalsIgnoreCase(c.getCropStatus())).count());
        summary.put("Growing", allCrops.stream().filter(c -> "Growing".equalsIgnoreCase(c.getCropStatus())).count());
        summary.put("Harvested", allCrops.stream().filter(c -> "Harvested".equalsIgnoreCase(c.getCropStatus())).count());
        return summary;
    }

    public List<FarmActivity> getActivityReport(
            String keyword,
            String activityType,
            Long farmerId,
            Long farmId,
            LocalDate startDate,
            LocalDate endDate) {
        return farmActivityService.getAllActivities(keyword, activityType, null, null, farmerId, farmId).stream()
                .filter(a -> startDate == null || !a.getActivityDate().isBefore(startDate))
                .filter(a -> endDate == null || !a.getActivityDate().isAfter(endDate))
                .toList();
    }

    public List<Expense> getExpenseReport(String keyword, LocalDate startDate, LocalDate endDate) {
        return expenseService.getAllExpenses(keyword, null, null, null, null).stream()
                .filter(e -> startDate == null || !e.getExpenseDate().isBefore(startDate))
                .filter(e -> endDate == null || !e.getExpenseDate().isAfter(endDate))
                .toList();
    }

    public List<Income> getIncomeReport(String keyword, LocalDate startDate, LocalDate endDate) {
        return incomeService.getAllIncomes(keyword, null, null, null, null).stream()
                .filter(i -> startDate == null || !i.getIncomeDate().isBefore(startDate))
                .filter(i -> endDate == null || !i.getIncomeDate().isAfter(endDate))
                .toList();
    }

    public List<CategorySummary> summarizeExpensesByCategory(List<Expense> expenses) {
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        for (Expense e : expenses) {
            grouped.merge(e.getExpenseCategory(), e.getAmount(), BigDecimal::add);
        }
        return grouped.entrySet().stream()
                .map(entry -> new CategorySummary(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<Resource> getResourceReport(String keyword) {
        return resourceService.getAllResources(keyword, null, false);
    }

    public List<Resource> getLowStockResources() {
        return resourceService.getAllResources(null, null, true);
    }

    public List<CategorySummary> summarizeResourcesByCategory(List<Resource> resources) {
        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        for (Resource r : resources) {
            grouped.merge(r.getResourceCategory(), r.getQuantity(), BigDecimal::add);
        }
        return grouped.entrySet().stream()
                .map(entry -> new CategorySummary(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<HarvestRecord> getHarvestReport(String keyword, LocalDate startDate, LocalDate endDate) {
        return harvestRecordService.getAllHarvests(keyword, null, startDate, endDate);
    }

    public Map<String, Long> getActivityCountsByType(List<FarmActivity> activities) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (FarmActivity a : activities) {
            counts.merge(a.getActivityType(), 1L, Long::sum);
        }
        return counts;
    }

    public Map<String, BigDecimal> getHarvestQuantitiesByCrop(List<HarvestRecord> harvests) {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (HarvestRecord h : harvests) {
            totals.merge(h.getCrop().getCropName(), h.getHarvestQuantity(), BigDecimal::add);
        }
        return totals;
    }
}
