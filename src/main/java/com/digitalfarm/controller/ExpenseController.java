package com.digitalfarm.controller;

import com.digitalfarm.entity.Expense;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.FarmActivity;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.service.ExpenseService;
import com.digitalfarm.service.FarmActivityService;
import com.digitalfarm.service.FarmService;
import com.digitalfarm.service.FarmerService;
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
 * Handles web requests for Module 4 - Part A: Expense Management.
 */
@Controller
@RequestMapping("/expenses")
public class ExpenseController {

    public record FarmOption(Long id, String farmName) {
    }

    public record ActivityOption(Long id, String activityName, LocalDate activityDate) {
    }

    private static final List<String> EXPENSE_CATEGORIES = List.of(
            "Seeds",
            "Fertilizers",
            "Pesticides",
            "Labour",
            "Machinery",
            "Irrigation",
            "Transportation",
            "Electricity",
            "Equipment",
            "Maintenance",
            "Other"
    );

    private static final List<String> PAYMENT_METHODS = List.of(
            "Cash",
            "UPI",
            "Bank Transfer",
            "Card",
            "Other"
    );

    private final ExpenseService expenseService;
    private final FarmerService farmerService;
    private final FarmService farmService;
    private final FarmActivityService farmActivityService;

    public ExpenseController(
            ExpenseService expenseService,
            FarmerService farmerService,
            FarmService farmService,
            FarmActivityService farmActivityService) {
        this.expenseService = expenseService;
        this.farmerService = farmerService;
        this.farmService = farmService;
        this.farmActivityService = farmActivityService;
    }

    @ModelAttribute("brandName")
    public String brandName() {
        return "AgriTrack Digital Farm";
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @ModelAttribute("expenseCategories")
    public List<String> expenseCategories() {
        return EXPENSE_CATEGORIES;
    }

    @ModelAttribute("paymentMethods")
    public List<String> paymentMethods() {
        return PAYMENT_METHODS;
    }

    @GetMapping
    public String listExpenses(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "farmerId", required = false) Long farmerId,
            @RequestParam(value = "farmId", required = false) Long farmId,
            @RequestParam(value = "expenseDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expenseDate,
            Model model) {

        model.addAttribute("expenses", expenseService.getAllExpenses(keyword, category, farmerId, farmId, expenseDate));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedCategory", category == null ? "" : category.trim());
        model.addAttribute("selectedFarmerId", farmerId);
        model.addAttribute("selectedFarmId", farmId);
        model.addAttribute("selectedDate", expenseDate);
        model.addAttribute("farmers", farmerService.getAllFarmers(null));
        model.addAttribute("farms", farmerId != null ? farmService.getFarmsByFarmerId(farmerId) : farmService.getAllFarms(null));
        model.addAttribute("totalExpensesAmount", expenseService.getTotalExpenses());
        return "expense-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Expense expense = new Expense();
        expense.setFarmer(new Farmer());
        expense.setFarm(new Farm());
        expense.setRelatedActivity(new FarmActivity());
        expense.setExpenseDate(LocalDate.now());

        populateFormDropdowns(model, expense);
        model.addAttribute("expense", expense);
        model.addAttribute("isEdit", false);
        return "expense-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Expense expense = expenseService.getExpenseById(id);
            if (expense.getRelatedActivity() == null) {
                expense.setRelatedActivity(new FarmActivity());
            }
            populateFormDropdowns(model, expense);
            model.addAttribute("expense", expense);
            model.addAttribute("isEdit", true);
            return "expense-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/expenses";
        }
    }

    @PostMapping("/save")
    public String saveExpense(
            @Valid @ModelAttribute("expense") Expense expense,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = expense.getId() != null;

        if (expense.getFarmer() == null || expense.getFarmer().getId() == null) {
            bindingResult.rejectValue("farmer", "error.expense", "Please select a registered farmer.");
        }
        if (expense.getFarm() == null || expense.getFarm().getId() == null) {
            bindingResult.rejectValue("farm", "error.expense", "Please select a registered farm.");
        }

        if (bindingResult.hasErrors()) {
            ensureNestedObjects(expense);
            populateFormDropdowns(model, expense);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "expense-form";
        }

        try {
            Expense saved = expenseService.saveExpense(expense);
            String actionLabel = isEdit ? "updated" : "recorded";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Expense \"" + saved.getExpenseTitle() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/expenses";
        } catch (IllegalArgumentException ex) {
            ensureNestedObjects(expense);
            populateFormDropdowns(model, expense);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "expense-form";
        }
    }

    @GetMapping("/{id}")
    public String viewExpenseDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Expense expense = expenseService.getExpenseById(id);
            model.addAttribute("expense", expense);
            return "expense-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/expenses";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteExpense(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Expense expense = expenseService.getExpenseById(id);
            expenseService.deleteExpense(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Expense \"" + expense.getExpenseTitle() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/expenses";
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

    @GetMapping("/api/activities")
    @ResponseBody
    public List<ActivityOption> getActivitiesByFarm(@RequestParam("farmId") Long farmId) {
        if (farmId == null) {
            return Collections.emptyList();
        }
        return farmActivityService.getActivitiesByFarmId(farmId).stream()
                .map(act -> new ActivityOption(act.getId(), act.getActivityName(), act.getActivityDate()))
                .toList();
    }

    private void populateFormDropdowns(Model model, Expense expense) {
        model.addAttribute("farmers", farmerService.getAllFarmers(null));

        Long farmerId = expense.getFarmer() != null ? expense.getFarmer().getId() : null;
        Long farmId = expense.getFarm() != null ? expense.getFarm().getId() : null;

        model.addAttribute("farms", farmerId != null ? farmService.getFarmsByFarmerId(farmerId) : Collections.emptyList());
        model.addAttribute("activities", farmId != null ? farmActivityService.getActivitiesByFarmId(farmId) : Collections.emptyList());
    }

    private void ensureNestedObjects(Expense expense) {
        if (expense.getFarmer() == null) {
            expense.setFarmer(new Farmer());
        }
        if (expense.getFarm() == null) {
            expense.setFarm(new Farm());
        }
        if (expense.getRelatedActivity() == null) {
            expense.setRelatedActivity(new FarmActivity());
        }
    }
}
