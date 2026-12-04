package com.digitalfarm.controller;

import com.digitalfarm.service.CropService;
import com.digitalfarm.service.ExpenseService;
import com.digitalfarm.service.FarmActivityService;
import com.digitalfarm.service.FarmService;
import com.digitalfarm.service.FarmerService;
import com.digitalfarm.service.IncomeService;
import com.digitalfarm.service.ResourceService;
import java.math.BigDecimal;
import java.time.Year;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles requests for the main Dashboard Home page of the Digital Farm Management System.
 */
@Controller
public class DashboardController {

    private final FarmerService farmerService;
    private final FarmService farmService;
    private final CropService cropService;
    private final FarmActivityService farmActivityService;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final ResourceService resourceService;

    public DashboardController(
            FarmerService farmerService,
            FarmService farmService,
            CropService cropService,
            FarmActivityService farmActivityService,
            ExpenseService expenseService,
            IncomeService incomeService,
            ResourceService resourceService) {
        this.farmerService = farmerService;
        this.farmService = farmService;
        this.cropService = cropService;
        this.farmActivityService = farmActivityService;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
        this.resourceService = resourceService;
    }

    /**
     * Lightweight view model representing a sidebar/dashboard module link.
     */
    public record ModuleLink(String key, String iconClass, String title, String description, String badgeText, String url) {
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute(
                "systemTitle",
                "Digital Farm Activity Recording, Expense Tracking and Agricultural Resource Management System");
        model.addAttribute("brandName", "AgriTrack Digital Farm");
        model.addAttribute("currentYear", Year.now().getValue());

        BigDecimal totalExpenses = expenseService.getTotalExpenses();
        BigDecimal totalIncome = incomeService.getTotalIncome();
        BigDecimal netProfit = totalIncome.subtract(totalExpenses);
        boolean isProfit = netProfit.compareTo(BigDecimal.ZERO) >= 0;

        // Live counts & financial totals from H2 database
        model.addAttribute("totalFarmers", farmerService.countFarmers());
        model.addAttribute("totalFarms", farmService.countFarms());
        model.addAttribute("totalCrops", cropService.countCrops());
        model.addAttribute("totalActivities", farmActivityService.countActivities());
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("netProfitAbs", netProfit.abs());
        model.addAttribute("isProfit", isProfit);
        model.addAttribute("totalResourceTypes", resourceService.countResourceTypes());
        model.addAttribute("totalAvailableStock", resourceService.getTotalAvailableStock());
        model.addAttribute("lowStockCount", resourceService.countLowStockResources());

        List<ModuleLink> modules = List.of(
                new ModuleLink(
                        "farmers",
                        "bi-people-fill",
                        "Farmer Management",
                        "Register farmers, manage profiles, and search farm owners across villages.",
                        "Module 1",
                        "/farmers"),
                new ModuleLink(
                        "farms",
                        "bi-geo-alt-fill",
                        "Farm and Crop Management",
                        "Manage farm plots, GPS map locations, and seasonal crop cultivation records.",
                        "Module 2",
                        "/farms"),
                new ModuleLink(
                        "activities",
                        "bi-journal-check",
                        "Farm Activity Recording",
                        "Log daily field operations such as plowing, sowing, irrigation, and fertilization.",
                        "Module 3",
                        "/activities"),
                new ModuleLink(
                        "expenses",
                        "bi-cash-stack",
                        "Expense and Income Tracking",
                        "Record farm expenses, crop sales income, and monitor net profit or loss.",
                        "Module 4",
                        "/expenses"),
                new ModuleLink(
                        "resources",
                        "bi-box-seam",
                        "Agricultural Resource Management",
                        "Monitor agricultural inputs, tool availability, and low-stock inventory alerts.",
                        "Module 5",
                        "/resources"),
                new ModuleLink(
                        "reports",
                        "bi-file-earmark-bar-graph",
                        "Reports and Analytics",
                        "View charts, harvest logs, printable summaries, and exportable CSV reports.",
                        "Module 6",
                        "/reports")
        );

        model.addAttribute("modules", modules);
        return "dashboard";
    }

    @GetMapping("/finance/summary")
    public String showFinancialSummary(Model model) {
        YearMonth currentMonth = YearMonth.now();
        BigDecimal totalExpenses = expenseService.getTotalExpenses();
        BigDecimal totalIncome = incomeService.getTotalIncome();
        BigDecimal netProfit = totalIncome.subtract(totalExpenses);
        boolean isProfit = netProfit.compareTo(BigDecimal.ZERO) >= 0;

        model.addAttribute("brandName", "AgriTrack Digital Farm");
        model.addAttribute("currentYear", Year.now().getValue());
        model.addAttribute("currentMonthLabel", currentMonth.toString());
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("totalIncome", totalIncome);
        model.addAttribute("monthlyExpenses", expenseService.getMonthlyExpenses(currentMonth));
        model.addAttribute("monthlyIncome", incomeService.getMonthlyIncome(currentMonth));
        model.addAttribute("netProfitAbs", netProfit.abs());
        model.addAttribute("isProfit", isProfit);
        model.addAttribute("totalResourceTypes", resourceService.countResourceTypes());
        model.addAttribute("totalAvailableStock", resourceService.getTotalAvailableStock());
        model.addAttribute("lowStockCount", resourceService.countLowStockResources());
        model.addAttribute("expenseCategoriesSummary", expenseService.getCategoryBreakdown());
        model.addAttribute("incomeCategoriesSummary", incomeService.getCategoryBreakdown());
        model.addAttribute("recentExpenses", expenseService.getAllExpenses(null, null, null, null, null));
        model.addAttribute("recentIncomes", incomeService.getAllIncomes(null, null, null, null, null));
        return "finance-summary";
    }
}
