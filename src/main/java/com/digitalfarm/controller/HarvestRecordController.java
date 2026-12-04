package com.digitalfarm.controller;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.HarvestRecord;
import com.digitalfarm.service.CropService;
import com.digitalfarm.service.FarmService;
import com.digitalfarm.service.HarvestRecordService;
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
 * Handles web requests for Yield and Harvest Records (Module 6).
 */
@Controller
@RequestMapping("/harvests")
public class HarvestRecordController {

    public record CropOption(Long id, String cropName, String cropVariety) {
    }

    private static final List<String> QUALITY_OPTIONS = List.of(
            "Grade A (Premium)",
            "Grade B (Standard)",
            "Grade C (Fair)",
            "Damaged / Low Quality"
    );

    private static final List<String> HARVEST_UNITS = List.of(
            "Kg",
            "Quintal",
            "Ton",
            "Bags",
            "Crates"
    );

    private final HarvestRecordService harvestRecordService;
    private final FarmService farmService;
    private final CropService cropService;

    public HarvestRecordController(
            HarvestRecordService harvestRecordService,
            FarmService farmService,
            CropService cropService) {
        this.harvestRecordService = harvestRecordService;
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

    @ModelAttribute("qualityOptions")
    public List<String> qualityOptions() {
        return QUALITY_OPTIONS;
    }

    @ModelAttribute("harvestUnits")
    public List<String> harvestUnits() {
        return HARVEST_UNITS;
    }

    @GetMapping
    public String listHarvests(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "farmId", required = false) Long farmId,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {

        model.addAttribute("harvests", harvestRecordService.getAllHarvests(keyword, farmId, startDate, endDate));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedFarmId", farmId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("farms", farmService.getAllFarms(null));
        model.addAttribute("totalHarvestCount", harvestRecordService.countHarvests());
        model.addAttribute("totalHarvestQuantity", harvestRecordService.getTotalHarvestQuantity());
        return "harvest-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        HarvestRecord record = new HarvestRecord();
        record.setFarm(new Farm());
        record.setCrop(new Crop());
        record.setHarvestDate(LocalDate.now());

        model.addAttribute("harvest", record);
        model.addAttribute("farms", farmService.getAllFarms(null));
        model.addAttribute("crops", Collections.emptyList());
        model.addAttribute("isEdit", false);
        return "harvest-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            HarvestRecord record = harvestRecordService.getHarvestById(id);
            model.addAttribute("harvest", record);
            model.addAttribute("farms", farmService.getAllFarms(null));
            model.addAttribute("crops", cropService.getCropsByFarmId(record.getFarm().getId()));
            model.addAttribute("isEdit", true);
            return "harvest-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/harvests";
        }
    }

    @PostMapping("/save")
    public String saveHarvest(
            @Valid @ModelAttribute("harvest") HarvestRecord harvest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = harvest.getId() != null;
        if (harvest.getFarm() == null || harvest.getFarm().getId() == null) {
            bindingResult.rejectValue("farm", "error.harvest", "Please select a registered farm.");
        }
        if (harvest.getCrop() == null || harvest.getCrop().getId() == null) {
            bindingResult.rejectValue("crop", "error.harvest", "Please select a registered crop.");
        }

        if (bindingResult.hasErrors()) {
            populateFormDropdowns(model, harvest);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "harvest-form";
        }

        try {
            HarvestRecord saved = harvestRecordService.saveHarvest(harvest);
            String actionLabel = isEdit ? "updated" : "recorded";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Harvest record #" + saved.getId() + " for \"" + saved.getCrop().getCropName() + "\" "
                            + actionLabel + " successfully.");
            return "redirect:/harvests";
        } catch (IllegalArgumentException ex) {
            populateFormDropdowns(model, harvest);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "harvest-form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteHarvest(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            harvestRecordService.deleteHarvest(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Harvest record #" + id + " deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/harvests";
    }

    @GetMapping("/api/crops")
    @ResponseBody
    public List<CropOption> getCropsByFarm(@RequestParam("farmId") Long farmId) {
        if (farmId == null) {
            return Collections.emptyList();
        }
        return cropService.getCropsByFarmId(farmId).stream()
                .map(c -> new CropOption(c.getId(), c.getCropName(), c.getCropVariety()))
                .toList();
    }

    private void populateFormDropdowns(Model model, HarvestRecord harvest) {
        if (harvest.getFarm() == null) {
            harvest.setFarm(new Farm());
        }
        if (harvest.getCrop() == null) {
            harvest.setCrop(new Crop());
        }
        model.addAttribute("farms", farmService.getAllFarms(null));
        Long farmId = harvest.getFarm().getId();
        model.addAttribute("crops", farmId != null ? cropService.getCropsByFarmId(farmId) : Collections.emptyList());
    }
}
