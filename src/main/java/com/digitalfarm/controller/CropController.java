package com.digitalfarm.controller;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.service.CropService;
import com.digitalfarm.service.FarmService;
import jakarta.validation.Valid;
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
 * Handles web requests for Module 2 - Part B: Crop Management.
 */
@Controller
@RequestMapping("/crops")
public class CropController {

    private final CropService cropService;
    private final FarmService farmService;

    public CropController(CropService cropService, FarmService farmService) {
        this.cropService = cropService;
        this.farmService = farmService;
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
    public String listCrops(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "season", required = false) String season,
            @RequestParam(value = "status", required = false) String status,
            Model model) {

        model.addAttribute("crops", cropService.getAllCrops(keyword, season, status));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedSeason", season == null ? "" : season.trim());
        model.addAttribute("selectedStatus", status == null ? "" : status.trim());
        model.addAttribute("totalCrops", cropService.countCrops());
        return "crop-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        Crop crop = new Crop();
        crop.setFarm(new Farm());
        model.addAttribute("crop", crop);
        model.addAttribute("farms", farmService.getAllFarms(null));
        model.addAttribute("isEdit", false);
        return "crop-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Crop crop = cropService.getCropById(id);
            model.addAttribute("crop", crop);
            model.addAttribute("farms", farmService.getAllFarms(null));
            model.addAttribute("isEdit", true);
            return "crop-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/crops";
        }
    }

    @PostMapping("/save")
    public String saveCrop(
            @Valid @ModelAttribute("crop") Crop crop,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = crop.getId() != null;
        if (crop.getFarm() == null || crop.getFarm().getId() == null) {
            bindingResult.rejectValue("farm", "error.crop", "Please select a registered farm.");
        }

        if (bindingResult.hasErrors()) {
            if (crop.getFarm() == null) {
                crop.setFarm(new Farm());
            }
            model.addAttribute("farms", farmService.getAllFarms(null));
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "crop-form";
        }

        try {
            Crop saved = cropService.saveCrop(crop);
            String actionLabel = isEdit ? "updated" : "registered";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Crop \"" + saved.getCropName() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/crops";
        } catch (IllegalArgumentException ex) {
            if (crop.getFarm() == null) {
                crop.setFarm(new Farm());
            }
            model.addAttribute("farms", farmService.getAllFarms(null));
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "crop-form";
        }
    }

    @GetMapping("/{id}")
    public String viewCropDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Crop crop = cropService.getCropById(id);
            model.addAttribute("crop", crop);
            return "crop-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/crops";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteCrop(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Crop crop = cropService.getCropById(id);
            cropService.deleteCrop(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Crop \"" + crop.getCropName() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/crops";
    }
}
