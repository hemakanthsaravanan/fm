package com.digitalfarm.controller;

import com.digitalfarm.entity.Resource;
import com.digitalfarm.service.ResourceService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles web requests for Module 5: Agricultural Resource Management.
 */
@Controller
@RequestMapping("/resources")
public class ResourceController {

    private static final List<String> RESOURCE_CATEGORIES = List.of(
            "Seeds",
            "Fertilizers",
            "Pesticides",
            "Farming Equipment",
            "Tools",
            "Irrigation Materials",
            "Other Resources"
    );

    private static final List<String> RESOURCE_UNITS = List.of(
            "kg",
            "litre",
            "pieces",
            "bags",
            "packets",
            "metres",
            "units"
    );

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @ModelAttribute("brandName")
    public String brandName() {
        return "AgriTrack Digital Farm";
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @ModelAttribute("resourceCategories")
    public List<String> resourceCategories() {
        return RESOURCE_CATEGORIES;
    }

    @ModelAttribute("resourceUnits")
    public List<String> resourceUnits() {
        return RESOURCE_UNITS;
    }

    @GetMapping
    public String listResources(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "lowStockOnly", defaultValue = "false") boolean lowStockOnly,
            Model model) {

        model.addAttribute("resources", resourceService.getAllResources(keyword, category, lowStockOnly));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedCategory", category == null ? "" : category.trim());
        model.addAttribute("lowStockOnly", lowStockOnly);
        model.addAttribute("totalResourceTypes", resourceService.countResourceTypes());
        model.addAttribute("totalAvailableStock", resourceService.getTotalAvailableStock());
        model.addAttribute("lowStockCount", resourceService.countLowStockResources());
        return "resource-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Resource resource = new Resource();
        resource.setPurchaseDate(LocalDate.now());
        resource.setMinimumStockLevel(new BigDecimal("10.00"));
        model.addAttribute("resource", resource);
        model.addAttribute("isEdit", false);
        return "resource-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Resource resource = resourceService.getResourceById(id);
            model.addAttribute("resource", resource);
            model.addAttribute("isEdit", true);
            return "resource-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/resources";
        }
    }

    @PostMapping("/save")
    public String saveResource(
            @Valid @ModelAttribute("resource") Resource resource,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = resource.getId() != null;
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "resource-form";
        }

        try {
            Resource saved = resourceService.saveResource(resource);
            String actionLabel = isEdit ? "updated" : "registered";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resource \"" + saved.getResourceName() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/resources";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "resource-form";
        }
    }

    @GetMapping("/{id}")
    public String viewResourceDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Resource resource = resourceService.getResourceById(id);
            model.addAttribute("resource", resource);
            return "resource-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/resources";
        }
    }

    @PostMapping("/{id}/stock")
    public String updateStock(
            @PathVariable("id") Long id,
            @RequestParam("newQuantity") BigDecimal newQuantity,
            @RequestParam(value = "redirectTarget", defaultValue = "details") String redirectTarget,
            RedirectAttributes redirectAttributes) {
        try {
            Resource updated = resourceService.updateStock(id, newQuantity);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Stock for \"" + updated.getResourceName() + "\" updated to "
                            + updated.getQuantity() + " " + updated.getUnit() + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "list".equals(redirectTarget) ? "redirect:/resources" : "redirect:/resources/" + id;
    }

    @PostMapping("/delete/{id}")
    public String deleteResource(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Resource resource = resourceService.getResourceById(id);
            resourceService.deleteResource(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Resource \"" + resource.getResourceName() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/resources";
    }
}
