package com.digitalfarm.controller;

import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.service.CropService;
import com.digitalfarm.service.FarmService;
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
 * Handles web requests for Module 2 - Part A: Farm Management.
 */
@Controller
@RequestMapping("/farms")
public class FarmController {

    private final FarmService farmService;
    private final FarmerService farmerService;
    private final CropService cropService;

    public FarmController(FarmService farmService, FarmerService farmerService, CropService cropService) {
        this.farmService = farmService;
        this.farmerService = farmerService;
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

    @GetMapping
    public String listFarms(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        model.addAttribute("farms", farmService.getAllFarms(keyword));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("totalFarms", farmService.countFarms());
        return "farm-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Farm farm = new Farm();
        farm.setFarmer(new Farmer());
        farm.setRegistrationDate(LocalDate.now());
        model.addAttribute("farm", farm);
        model.addAttribute("farmers", farmerService.getAllFarmers(null));
        model.addAttribute("isEdit", false);
        return "farm-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Farm farm = farmService.getFarmById(id);
            model.addAttribute("farm", farm);
            model.addAttribute("farmers", farmerService.getAllFarmers(null));
            model.addAttribute("isEdit", true);
            return "farm-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/farms";
        }
    }

    @PostMapping("/save")
    public String saveFarm(
            @Valid @ModelAttribute("farm") Farm farm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = farm.getId() != null;
        if (farm.getFarmer() == null || farm.getFarmer().getId() == null) {
            bindingResult.rejectValue("farmer", "error.farm", "Please select a registered farmer.");
        }

        if (bindingResult.hasErrors()) {
            if (farm.getFarmer() == null) {
                farm.setFarmer(new Farmer());
            }
            model.addAttribute("farmers", farmerService.getAllFarmers(null));
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "farm-form";
        }

        try {
            Farm saved = farmService.saveFarm(farm);
            String actionLabel = isEdit ? "updated" : "registered";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farm \"" + saved.getFarmName() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/farms";
        } catch (IllegalArgumentException ex) {
            if (farm.getFarmer() == null) {
                farm.setFarmer(new Farmer());
            }
            model.addAttribute("farmers", farmerService.getAllFarmers(null));
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "farm-form";
        }
    }

    @GetMapping("/{id}")
    public String viewFarmDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Farm farm = farmService.getFarmById(id);
            model.addAttribute("farm", farm);
            model.addAttribute("farmCrops", cropService.getCropsByFarmId(id));
            return "farm-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/farms";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteFarm(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Farm farm = farmService.getFarmById(id);
            farmService.deleteFarm(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Farm \"" + farm.getFarmName() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/farms";
    }
}
