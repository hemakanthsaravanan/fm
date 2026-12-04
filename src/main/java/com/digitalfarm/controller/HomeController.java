package com.digitalfarm.controller;

import java.time.Year;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Handles requests for the public landing/homepage of the Digital Farm Management System.
 */
@Controller
public class HomeController {

    /**
     * Lightweight view model representing a high-level system capability card on the homepage.
     */
    public record FeatureCard(String iconClass, String title, String description) {
    }

    @GetMapping({"/", "/home"})
    public String showHomePage(Model model) {
        model.addAttribute(
                "systemTitle",
                "Digital Farm Activity Recording, Expense Tracking and Agricultural Resource Management System");
        model.addAttribute("brandName", "AgriTrack Digital Farm");
        model.addAttribute("currentYear", Year.now().getValue());

        List<FeatureCard> overviewFeatures = List.of(
                new FeatureCard(
                        "bi-journal-check",
                        "Farm Activity Recording",
                        "Log daily field operations such as plowing, sowing, irrigation, and fertilization in one organized place."),
                new FeatureCard(
                        "bi-cash-stack",
                        "Expense Tracking",
                        "Record farm expenditures across seeds, labor, fuel, and equipment to keep seasonal budgets transparent."),
                new FeatureCard(
                        "bi-box-seam",
                        "Resource Management",
                        "Monitor agricultural inputs, tool availability, and storage stock levels to prevent shortages."),
                new FeatureCard(
                        "bi-flower1",
                        "Crop & Field Overview",
                        "Track crop varieties, planting dates, and field plots across every growing cycle."),
                new FeatureCard(
                        "bi-bar-chart-line",
                        "Yield & Harvest Logs",
                        "Compare expected versus actual harvest quantities to evaluate field productivity over time."),
                new FeatureCard(
                        "bi-file-earmark-text",
                        "Summary Reports",
                        "Review clear activity and cost summaries to support smarter seasonal planning decisions.")
        );

        model.addAttribute("features", overviewFeatures);
        return "index";
    }
}
