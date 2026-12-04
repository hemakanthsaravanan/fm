package com.digitalfarm.controller;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.entity.Income;
import com.digitalfarm.service.CropService;
import com.digitalfarm.service.FarmService;
import com.digitalfarm.service.FarmerService;
import com.digitalfarm.service.IncomeService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles web requests for Module 4 - Part B: Income Management.
 */
@Controller
@RequestMapping("/incomes")
public class IncomeController {

    public record FarmOption(Long id, String farmName) {
    }

    public record CropOption(Long id, String cropName, String cropVariety) {
    }

    private static final List<String> INCOME_CATEGORIES = List.of(
            "Crop Sales",
            "Vegetable Sales",
            "Fruit Sales",
            "Livestock Sales",
            "Dairy Products",
            "Other Agricultural Income"
    );

    private static final List<String> PAYMENT_METHODS = List.of(
            "Cash",
            "UPI",
            "Bank Transfer",
            "Card",
            "Other"
    );

    private final IncomeService incomeService;
    private final FarmerService farmerService;
    private final FarmService farmService;
    private final CropService cropService;

    public IncomeController(
            IncomeService incomeService,
            FarmerService farmerService,
            FarmService farmService,
            CropService cropService) {
        this.incomeService = incomeService;
        this.farmerService = farmerService;
        this.farmService = farmService;
        this.cropService = cropService;
    }

    @ModelAttribute("brandName")
    public String brandName() {
        return "AgriTrack Digital Farm";
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @ModelAttribute("incomeCategories")
    public List<String> incomeCategories() {
        return INCOME_CATEGORIES;
    }

    @ModelAttribute("paymentMethods")
    public List<String> paymentMethods() {
        return PAYMENT_METHODS;
    }

    @GetMapping
    public String listIncomes(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "farmerId", required = false) Long farmerId,
            @RequestParam(value = "farmId", required = false) Long farmId,
            @RequestParam(value = "incomeDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate incomeDate,
            Model model) {

        model.addAttribute("incomes", incomeService.getAllIncomes(keyword, category, farmerId, farmId, incomeDate));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedCategory", category == null ? "" : category.trim());
        model.addAttribute("selectedFarmerId", farmerId);
        model.addAttribute("selectedFarmId", farmId);
        model.addAttribute("selectedDate", incomeDate);
        model.addAttribute("farmers", farmerService.getAllFarmers(null));
        model.addAttribute("farms", farmerId != null ? farmService.getFarmsByFarmerId(farmerId) : farmService.getAllFarms(null));
        model.addAttribute("totalIncomeAmount", incomeService.getTotalIncome());
        return "income-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Income income = new Income();
        income.setFarmer(new Farmer());
        income.setFarm(new Farm());
        income.setRelatedCrop(new Crop());
        income.setIncomeDate(LocalDate.now());

        populateFormDropdowns(model, income);
        model.addAttribute("income", income);
        model.addAttribute("isEdit", false);
        return "income-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Income income = incomeService.getIncomeById(id);
            if (income.getRelatedCrop() == null) {
                income.setRelatedCrop(new Crop());
            }
            populateFormDropdowns(model, income);
            model.addAttribute("income", income);
            model.addAttribute("isEdit", true);
            return "income-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/incomes";
        }
    }

    @PostMapping("/save")
    public String saveIncome(
            @Valid @ModelAttribute("income") Income income,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = income.getId() != null;

        if (income.getFarmer() == null || income.getFarmer().getId() == null) {
            bindingResult.rejectValue("farmer", "error.income", "Please select a registered farmer.");
        }
        if (income.getFarm() == null || income.getFarm().getId() == null) {
            bindingResult.rejectValue("farm", "error.income", "Please select a registered farm.");
        }

        if (bindingResult.hasErrors()) {
            ensureNestedObjects(income);
            populateFormDropdowns(model, income);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "income-form";
        }

        try {
            Income saved = incomeService.saveIncome(income);
            String actionLabel = isEdit ? "updated" : "recorded";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Income \"" + saved.getIncomeTitle() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/incomes";
        } catch (IllegalArgumentException ex) {
            ensureNestedObjects(income);
            populateFormDropdowns(model, income);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "income-form";
        }
    }

    @GetMapping("/{id}")
    public String viewIncomeDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Income income = incomeService.getIncomeById(id);
            model.addAttribute("income", income);
            return "income-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/incomes";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteIncome(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Income income = incomeService.getIncomeById(id);
            incomeService.deleteIncome(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Income \"" + income.getIncomeTitle() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/incomes";
    }

    @GetMapping("/api/farms")
    @ResponseBody
    public List<FarmOption> getFarmsByFarmer(@RequestParam("farmerId") Long farmerId) {
        if (farmerId == null) {
            return Collections.emptyList();
        }
        return farmService.getFarmsByFarmerId(farmerId).stream()
                .map(farm -> new FarmOption(farm.getId(), farm.getFarmName()))
                .toList();
    }

    @GetMapping("/api/crops")
    @ResponseBody
    public List<CropOption> getCropsByFarm(@RequestParam("farmId") Long farmId) {
        if (farmId == null) {
            return Collections.emptyList();
        }
        return cropService.getCropsByFarmId(farmId).stream()
                .map(crop -> new CropOption(crop.getId(), crop.getCropName(), crop.getCropVariety()))
                .toList();
    }

    private void populateFormDropdowns(Model model, Income income) {
        model.addAttribute("farmers", farmerService.getAllFarmers(null));

        Long farmerId = income.getFarmer() != null ? income.getFarmer().getId() : null;
        Long farmId = income.getFarm() != null ? income.getFarm().getId() : null;

        model.addAttribute("farms", farmerId != null ? farmService.getFarmsByFarmerId(farmerId) : Collections.emptyList());
        model.addAttribute("crops", farmId != null ? cropService.getCropsByFarmId(farmId) : Collections.emptyList());
    }

    private void ensureNestedObjects(Income income) {
        if (income.getFarmer() == null) {
            income.setFarmer(new Farmer());
        }
        if (income.getFarm() == null) {
            income.setFarm(new Farm());
        }
        if (income.getRelatedCrop() == null) {
            income.setRelatedCrop(new Crop());
        }
    }
}
