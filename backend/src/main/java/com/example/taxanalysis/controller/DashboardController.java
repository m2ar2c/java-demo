package com.example.taxanalysis.controller;

import com.example.taxanalysis.dto.HighRiskTaxpayer;
import com.example.taxanalysis.dto.OverviewStatistics;
import com.example.taxanalysis.dto.ProjectAggregation;
import com.example.taxanalysis.dto.StatusAggregation;
import com.example.taxanalysis.service.TaxDashboardService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin
public class DashboardController {

    private final TaxDashboardService taxDashboardService;

    public DashboardController(TaxDashboardService taxDashboardService) {
        this.taxDashboardService = taxDashboardService;
    }

    @GetMapping("/overview")
    public OverviewStatistics getOverview(@RequestParam(value = "threshold", required = false) BigDecimal threshold) {
        return taxDashboardService.getOverviewStatistics(threshold);
    }

    @GetMapping("/high-risk")
    public List<HighRiskTaxpayer> getHighRiskTaxpayers(
            @RequestParam(value = "threshold", required = false) BigDecimal threshold) {
        return taxDashboardService.getHighRiskTaxpayers(threshold);
    }

    @GetMapping("/status")
    public List<StatusAggregation> getStatusAggregation() {
        return taxDashboardService.getStatusAggregation();
    }

    @GetMapping("/projects")
    public List<ProjectAggregation> getProjectAggregation() {
        return taxDashboardService.getProjectAggregation();
    }
}
