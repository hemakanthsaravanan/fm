package com.digitalfarm.controller;

import com.digitalfarm.entity.Farmer;
import com.digitalfarm.service.FarmerService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.Year;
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
 * Handles web requests for Module 1: Farmer Management.
 */
@Controller
@RequestMapping("/farmers")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @ModelAttribute("brandName")
    public String brandName() {
        return "AgriTrack Digital Farm";
    }

    @ModelAttribute("systemTitle")
    public String systemTitle() {
        return "Digital Farm Activity Recording, Expense Tracking and Agricultural Resource Management System";
    }

    @ModelAttribute("currentYear")
    public int currentYear() {
        return Year.now().getValue();
    }

    @GetMapping
    public String listFarmers(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("farmers", farmerService.getAllFarmers(keyword));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("totalFarmers", farmerService.countFarmers());
        return "farmer-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Farmer farmer = new Farmer();
        farmer.setRegistrationDate(LocalDate.now());
        model.addAttribute("farmer", farmer);
        model.addAttribute("isEdit", false);
        return "farmer-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Farmer farmer = farmerService.getFarmerById(id);
            model.addAttribute("farmer", farmer);
            model.addAttribute("isEdit", true);
            return "farmer-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/farmers";
        }
    }

    @PostMapping("/save")
    public String saveFarmer(
            @Valid @ModelAttribute("farmer") Farmer farmer,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = farmer.getId() != null;
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "farmer-form";
        }

        try {
            Farmer saved = farmerService.saveFarmer(farmer);
            String actionLabel = isEdit ? "updated" : "registered";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farmer \"" + saved.getFullName() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/farmers";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "farmer-form";
        }
    }

    @GetMapping("/{id}")
    public String viewFarmerDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Farmer farmer = farmerService.getFarmerById(id);
            model.addAttribute("farmer", farmer);
            return "farmer-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/farmers";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteFarmer(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Farmer farmer = farmerService.getFarmerById(id);
            farmerService.deleteFarmer(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farmer \"" + farmer.getFullName() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/farmers";
    }
}
