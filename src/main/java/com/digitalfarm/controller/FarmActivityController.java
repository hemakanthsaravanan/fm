package com.digitalfarm.controller;

import com.digitalfarm.entity.Crop;
import com.digitalfarm.entity.Farm;
import com.digitalfarm.entity.FarmActivity;
import com.digitalfarm.entity.Farmer;
import com.digitalfarm.service.CropService;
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
 * Handles web requests and dependent-dropdown endpoints for Module 3: Farm Activity Recording.
 */
@Controller
@RequestMapping("/activities")
public class FarmActivityController {

    public record FarmOption(Long id, String farmName) {
    }

    public record CropOption(Long id, String cropName, String cropVariety) {
    }

    private static final List<String> ACTIVITY_TYPES = List.of(
            "Land Preparation",
            "Ploughing",
            "Sowing",
            "Irrigation",
            "Fertilizer Application",
            "Pesticide Spraying",
            "Weed Removal",
            "Pruning",
            "Harvesting",
            "Other"
    );

    private static final List<String> ACTIVITY_STATUSES = List.of(
            "Planned",
            "In Progress",
            "Completed",
            "Cancelled"
    );

    private final FarmActivityService farmActivityService;
    private final FarmerService farmerService;
    private final FarmService farmService;
    private final CropService cropService;

    public FarmActivityController(
            FarmActivityService farmActivityService,
            FarmerService farmerService,
            FarmService farmService,
            CropService cropService) {
        this.farmActivityService = farmActivityService;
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

    @ModelAttribute("activityTypes")
    public List<String> activityTypes() {
        return ACTIVITY_TYPES;
    }

    @ModelAttribute("activityStatuses")
    public List<String> activityStatuses() {
        return ACTIVITY_STATUSES;
    }

    @GetMapping
    public String listActivities(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "activityType", required = false) String activityType,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "activityDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate activityDate,
            @RequestParam(value = "farmerId", required = false) Long farmerId,
            @RequestParam(value = "farmId", required = false) Long farmId,
            Model model) {

        model.addAttribute("activities", farmActivityService.getAllActivities(
                keyword, activityType, status, activityDate, farmerId, farmId));
        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("selectedType", activityType == null ? "" : activityType.trim());
        model.addAttribute("selectedStatus", status == null ? "" : status.trim());
        model.addAttribute("selectedDate", activityDate);
        model.addAttribute("selectedFarmerId", farmerId);
        model.addAttribute("selectedFarmId", farmId);
        model.addAttribute("farmers", farmerService.getAllFarmers(null));
        model.addAttribute("farms", farmerId != null ? farmService.getFarmsByFarmerId(farmerId) : farmService.getAllFarms(null));
        model.addAttribute("totalActivities", farmActivityService.countActivities());
        return "activity-list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        FarmActivity activity = new FarmActivity();
        activity.setFarmer(new Farmer());
        activity.setFarm(new Farm());
        activity.setCrop(new Crop());
        activity.setActivityDate(LocalDate.now());
        activity.setLabourCount(0);

        populateFormDropdowns(model, activity);
        model.addAttribute("activity", activity);
        model.addAttribute("isEdit", false);
        return "activity-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            FarmActivity activity = farmActivityService.getActivityById(id);
            if (activity.getCrop() == null) {
                activity.setCrop(new Crop());
            }
            populateFormDropdowns(model, activity);
            model.addAttribute("activity", activity);
            model.addAttribute("isEdit", true);
            return "activity-form";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/activities";
        }
    }

    @PostMapping("/save")
    public String saveActivity(
            @Valid @ModelAttribute("activity") FarmActivity activity,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        boolean isEdit = activity.getId() != null;

        if (activity.getFarmer() == null || activity.getFarmer().getId() == null) {
            bindingResult.rejectValue("farmer", "error.activity", "Please select a registered farmer.");
        }
        if (activity.getFarm() == null || activity.getFarm().getId() == null) {
            bindingResult.rejectValue("farm", "error.activity", "Please select a registered farm.");
        }

        if (bindingResult.hasErrors()) {
            ensureNestedObjects(activity);
            populateFormDropdowns(model, activity);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", "Please correct the highlighted form errors.");
            return "activity-form";
        }

        try {
            FarmActivity saved = farmActivityService.saveActivity(activity);
            String actionLabel = isEdit ? "updated" : "recorded";
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Activity \"" + saved.getActivityName() + "\" (ID: " + saved.getId() + ") " + actionLabel + " successfully.");
            return "redirect:/activities";
        } catch (IllegalArgumentException ex) {
            ensureNestedObjects(activity);
            populateFormDropdowns(model, activity);
            model.addAttribute("isEdit", isEdit);
            model.addAttribute("errorMessage", ex.getMessage());
            return "activity-form";
        }
    }

    @GetMapping("/{id}")
    public String viewActivityDetails(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            FarmActivity activity = farmActivityService.getActivityById(id);
            model.addAttribute("activity", activity);
            return "activity-details";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/activities";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteActivity(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            FarmActivity activity = farmActivityService.getActivityById(id);
            farmActivityService.deleteActivity(id);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Activity \"" + activity.getActivityName() + "\" (ID: " + id + ") deleted successfully.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/activities";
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

    private void populateFormDropdowns(Model model, FarmActivity activity) {
        model.addAttribute("farmers", farmerService.getAllFarmers(null));

        Long farmerId = activity.getFarmer() != null ? activity.getFarmer().getId() : null;
        Long farmId = activity.getFarm() != null ? activity.getFarm().getId() : null;

        model.addAttribute("farms", farmerId != null ? farmService.getFarmsByFarmerId(farmerId) : Collections.emptyList());
        model.addAttribute("crops", farmId != null ? cropService.getCropsByFarmId(farmId) : Collections.emptyList());
    }

    private void ensureNestedObjects(FarmActivity activity) {
        if (activity.getFarmer() == null) {
            activity.setFarmer(new Farmer());
        }
        if (activity.getFarm() == null) {
            activity.setFarm(new Farm());
        }
        if (activity.getCrop() == null) {
            activity.setCrop(new Crop());
        }
    }
}
