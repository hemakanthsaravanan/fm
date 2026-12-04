package com.digitalfarm.controller;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Expense;
import com.digitalfarm.entity.FarmActivity;
import com.digitalfarm.entity.HarvestRecord;
import com.digitalfarm.entity.Income;
import com.digitalfarm.entity.Resource;
import com.digitalfarm.service.CropService;
import com.digitalfarm.service.ExpenseService;
import com.digitalfarm.service.FarmActivityService;
import com.digitalfarm.service.FarmService;
import com.digitalfarm.service.FarmerService;
import com.digitalfarm.service.HarvestRecordService;
import com.digitalfarm.service.IncomeService;
import com.digitalfarm.service.ReportService;
import com.digitalfarm.service.ResourceService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles Reports, Analytics, Charts, and CSV Export endpoints (Module 6).
 */
@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final FarmerService farmerService;
    private final FarmService farmService;
    private final CropService cropService;
    private final FarmActivityService farmActivityService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final ResourceService resourceService;
    private final HarvestRecordService harvestRecordService;

    public ReportController(
            ReportService reportService,
            FarmerService farmerService,
            FarmService farmService,
            CropService cropService,
            FarmActivityService farmActivityService,
            ExpenseService expenseService,
            IncomeService incomeService,
            ResourceService resourceService,
            HarvestRecordService harvestRecordService) {
        this.reportService = reportService;
        this.farmerService = farmerService;
        this.farmService = farmService;
        this.cropService = cropService;
        this.farmActivityService = farmActivityService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
        this.resourceService = resourceService;
        this.harvestRecordService = harvestRecordService;
    }

    @ModelAttribute("brandName")
    public String brandName() {
        return "AgriTrack Digital Farm";
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @GetMapping
    public String showReportsDashboard(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "farmerId", required = false) Long farmerId,
            @RequestParam(value = "farmId", required = false) Long farmId,
            Model model) {

        String cleanKeyword = keyword == null ? "" : keyword.trim();

        // Overall KPI counts
        BigDecimal allExpenses = expenseService.getTotalExpenses();
        BigDecimal allIncome = incomeService.getTotalIncome();
        BigDecimal overallNet = allIncome.subtract(allExpenses);

        model.addAttribute("totalFarmers", farmerService.countFarmers());
        model.addAttribute("totalFarms", farmService.countFarms());
        model.addAttribute("totalCrops", cropService.countCrops());
        model.addAttribute("totalActivities", farmActivityService.countActivities());
        model.addAttribute("totalExpenses", allExpenses);
        model.addAttribute("totalIncome", allIncome);
        model.addAttribute("overallNetAbs", overallNet.abs());
        model.addAttribute("overallIsProfit", overallNet.compareTo(BigDecimal.ZERO) >= 0);
        model.addAttribute("totalResources", resourceService.countResourceTypes());
        model.addAttribute("totalHarvests", harvestRecordService.countHarvests());

        // Filtered Report Datasets
        List<ReportService.FarmerReportRow> farmerRows = reportService.getFarmerReport(cleanKeyword);
        List<Crop> crops = reportService.getCropReport(cleanKeyword, null);
        Map<String, Long> cropStatusSummary = reportService.getCropStatusSummary();
        List<FarmActivity> activities = reportService.getActivityReport(cleanKeyword, null, farmerId, farmId, startDate, endDate);
        List<Expense> expenses = reportService.getExpenseReport(cleanKeyword, startDate, endDate);
        List<Income> incomes = reportService.getIncomeReport(cleanKeyword, startDate, endDate);
        List<Resource> resources = reportService.getResourceReport(cleanKeyword);
        List<Resource> lowStockResources = reportService.getLowStockResources();
        List<HarvestRecord> harvests = reportService.getHarvestReport(cleanKeyword, startDate, endDate);

        BigDecimal filteredExpenseTotal = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal filteredIncomeTotal = incomes.stream()
                .map(Income::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal filteredNet = filteredIncomeTotal.subtract(filteredExpenseTotal);

        model.addAttribute("keyword", cleanKeyword);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("selectedFarmerId", farmerId);
        model.addAttribute("selectedFarmId", farmId);
        model.addAttribute("farmers", farmerService.getAllFarmers(null));
        model.addAttribute("farms", farmService.getAllFarms(null));

        model.addAttribute("farmerRows", farmerRows);
        model.addAttribute("crops", crops);
        model.addAttribute("cropStatusSummary", cropStatusSummary);
        model.addAttribute("activities", activities);
        model.addAttribute("expenses", expenses);
        model.addAttribute("incomes", incomes);
        model.addAttribute("filteredExpenseTotal", filteredExpenseTotal);
        model.addAttribute("filteredIncomeTotal", filteredIncomeTotal);
        model.addAttribute("filteredNetAbs", filteredNet.abs());
        model.addAttribute("filteredIsProfit", filteredNet.compareTo(BigDecimal.ZERO) >= 0);
        model.addAttribute("expenseCategorySummaries", reportService.summarizeExpensesByCategory(expenses));
        model.addAttribute("resources", resources);
        model.addAttribute("lowStockResources", lowStockResources);
        model.addAttribute("resourceCategorySummaries", reportService.summarizeResourcesByCategory(resources));
        model.addAttribute("harvests", harvests);

        // Chart.js Data
        Map<String, Long> activityCounts = reportService.getActivityCountsByType(activities);
        Map<String, BigDecimal> harvestByCrop = reportService.getHarvestQuantitiesByCrop(harvests);

        model.addAttribute("chartIncomeTotal", filteredIncomeTotal);
        model.addAttribute("chartExpenseTotal", filteredExpenseTotal);
        model.addAttribute("cropChartLabels", cropStatusSummary.keySet());
        model.addAttribute("cropChartValues", cropStatusSummary.values());
        model.addAttribute("activityChartLabels", activityCounts.keySet());
        model.addAttribute("activityChartValues", activityCounts.values());
        model.addAttribute("resourceChartLabels", resources.stream().map(Resource::getResourceName).toList());
        model.addAttribute("resourceChartValues", resources.stream().map(Resource::getQuantity).toList());
        model.addAttribute("harvestChartLabels", harvestByCrop.keySet());
        model.addAttribute("harvestChartValues", harvestByCrop.values());

        return "reports";
    }

    @GetMapping("/export/farmers")
    public ResponseEntity<byte[]> exportFarmersCsv(@RequestParam(value = "keyword", required = false) String keyword) {
        StringBuilder sb = new StringBuilder("Farmer ID,Full Name,Mobile,Village,District,State,Farm Count,Farms\n");
        for (ReportService.FarmerReportRow row : reportService.getFarmerReport(keyword)) {
            sb.append(row.farmer().getId()).append(',')
                    .append(escapeCsv(row.farmer().getFullName())).append(',')
                    .append(escapeCsv(row.farmer().getMobileNumber())).append(',')
                    .append(escapeCsv(row.farmer().getVillage())).append(',')
                    .append(escapeCsv(row.farmer().getDistrict())).append(',')
                    .append(escapeCsv(row.farmer().getState())).append(',')
                    .append(row.farmCount()).append(',')
                    .append(escapeCsv(row.farmNames())).append('\n');
        }
        return csvResponse("farmers-report.csv", sb.toString());
    }

    @GetMapping("/export/crops")
    public ResponseEntity<byte[]> exportCropsCsv(@RequestParam(value = "keyword", required = false) String keyword) {
        StringBuilder sb = new StringBuilder("Crop ID,Crop Name,Variety,Farm,Season,Area,Unit,Status\n");
        for (Crop c : reportService.getCropReport(keyword, null)) {
            sb.append(c.getId()).append(',')
                    .append(escapeCsv(c.getCropName())).append(',')
                    .append(escapeCsv(c.getCropVariety())).append(',')
                    .append(escapeCsv(c.getFarm().getFarmName())).append(',')
                    .append(escapeCsv(c.getSeason())).append(',')
                    .append(c.getCultivatedArea()).append(',')
                    .append(escapeCsv(c.getAreaUnit())).append(',')
                    .append(escapeCsv(c.getCropStatus())).append('\n');
        }
        return csvResponse("crops-report.csv", sb.toString());
    }

    @GetMapping("/export/activities")
    public ResponseEntity<byte[]> exportActivitiesCsv(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StringBuilder sb = new StringBuilder("Activity ID,Activity Name,Type,Farmer,Farm,Date,Cost,Status\n");
        for (FarmActivity a : reportService.getActivityReport(keyword, null, null, null, startDate, endDate)) {
            sb.append(a.getId()).append(',')
                    .append(escapeCsv(a.getActivityName())).append(',')
                    .append(escapeCsv(a.getActivityType())).append(',')
                    .append(escapeCsv(a.getFarmer().getFullName())).append(',')
                    .append(escapeCsv(a.getFarm().getFarmName())).append(',')
                    .append(a.getActivityDate()).append(',')
                    .append(a.getActivityCost()).append(',')
                    .append(escapeCsv(a.getActivityStatus())).append('\n');
        }
        return csvResponse("activities-report.csv", sb.toString());
    }

    @GetMapping("/export/finance")
    public ResponseEntity<byte[]> exportFinanceCsv(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StringBuilder sb = new StringBuilder("Type,ID,Title,Category,Farm,Date,Amount\n");
        for (Expense e : reportService.getExpenseReport(keyword, startDate, endDate)) {
            sb.append("Expense,").append(e.getId()).append(',')
                    .append(escapeCsv(e.getExpenseTitle())).append(',')
                    .append(escapeCsv(e.getExpenseCategory())).append(',')
                    .append(escapeCsv(e.getFarm().getFarmName())).append(',')
                    .append(e.getExpenseDate()).append(',')
                    .append(e.getAmount()).append('\n');
        }
        for (Income i : reportService.getIncomeReport(keyword, startDate, endDate)) {
            sb.append("Income,").append(i.getId()).append(',')
                    .append(escapeCsv(i.getIncomeTitle())).append(',')
                    .append(escapeCsv(i.getIncomeCategory())).append(',')
                    .append(escapeCsv(i.getFarm().getFarmName())).append(',')
                    .append(i.getIncomeDate()).append(',')
                    .append(i.getTotalAmount()).append('\n');
        }
        return csvResponse("financial-report.csv", sb.toString());
    }

    @GetMapping("/export/resources")
    public ResponseEntity<byte[]> exportResourcesCsv(@RequestParam(value = "keyword", required = false) String keyword) {
        StringBuilder sb = new StringBuilder("Resource ID,Name,Category,Type,Quantity,Unit,Low Stock,Supplier\n");
        for (Resource r : reportService.getResourceReport(keyword)) {
            sb.append(r.getId()).append(',')
                    .append(escapeCsv(r.getResourceName())).append(',')
                    .append(escapeCsv(r.getResourceCategory())).append(',')
                    .append(escapeCsv(r.getResourceType())).append(',')
                    .append(r.getQuantity()).append(',')
                    .append(escapeCsv(r.getUnit())).append(',')
                    .append(r.isLowStock() ? "YES" : "NO").append(',')
                    .append(escapeCsv(r.getSupplierName())).append('\n');
        }
        return csvResponse("resources-report.csv", sb.toString());
    }

    @GetMapping("/export/harvests")
    public ResponseEntity<byte[]> exportHarvestsCsv(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        StringBuilder sb = new StringBuilder("Harvest ID,Farm,Crop,Harvest Date,Quantity,Unit,Quality,Remarks\n");
        for (HarvestRecord h : reportService.getHarvestReport(keyword, startDate, endDate)) {
            sb.append(h.getId()).append(',')
                    .append(escapeCsv(h.getFarm().getFarmName())).append(',')
                    .append(escapeCsv(h.getCrop().getCropName())).append(',')
                    .append(h.getHarvestDate()).append(',')
                    .append(h.getHarvestQuantity()).append(',')
                    .append(escapeCsv(h.getUnit())).append(',')
                    .append(escapeCsv(h.getQuality())).append(',')
                    .append(escapeCsv(h.getRemarks())).append('\n');
        }
        return csvResponse("harvests-report.csv", sb.toString());
    }

    private ResponseEntity<byte[]> csvResponse(String filename, String content) {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
