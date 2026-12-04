package com.digitalfarm.controller;

import com.digitalfarm.entity.Farm;
import com.digitalfarm.service.FarmService;
import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Handles requests for the Digital Farm Location Map (Normal & Satellite Views).
 */
@Controller
@RequestMapping("/farm-map")
public class FarmMapController {

    public record FarmMarkerDto(
            Long id,
            String farmName,
            String farmerName,
            String location,
            String village,
            String district,
            String state,
            BigDecimal totalLandArea,
            String landAreaUnit,
            Double latitude,
            Double longitude) {
    }

    private final FarmService farmService;

    public FarmMapController(FarmService farmService) {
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
    public String showFarmMap(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "farmId", required = false) Long farmId,
            Model model) {

        List<Farm> allFarms = farmService.getAllFarms(keyword);
        List<Farm> mappedFarms = allFarms.stream()
                .filter(f -> f.getLatitude() != null && f.getLongitude() != null)
                .toList();

        model.addAttribute("keyword", keyword == null ? "" : keyword.trim());
        model.addAttribute("focusFarmId", farmId);
        model.addAttribute("mappedFarms", mappedFarms);
        model.addAttribute("totalFarmsCount", allFarms.size());
        model.addAttribute("mappedFarmsCount", mappedFarms.size());
        return "farm-map";
    }

    @GetMapping("/api/farms")
    @ResponseBody
    public List<FarmMarkerDto> getFarmMarkers(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return farmService.getAllFarms(keyword).stream()
                .filter(f -> f.getLatitude() != null && f.getLongitude() != null)
                .map(f -> new FarmMarkerDto(
                        f.getId(),
                        f.getFarmName(),
                        f.getFarmer().getFullName(),
                        f.getLocation(),
                        f.getVillage(),
                        f.getDistrict(),
                        f.getState(),
                        f.getTotalLandArea(),
                        f.getLandAreaUnit(),
                        f.getLatitude(),
                        f.getLongitude()))
                .toList();
    }
}
