package com.inptic.labomedical.controller;

import com.inptic.labomedical.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String index(Model model) {
        model.addAttribute("stats", dashboardService.calculerStatistiques());
        model.addAttribute("activePage", "dashboard");
        return "dashboard/index";
    }
}
