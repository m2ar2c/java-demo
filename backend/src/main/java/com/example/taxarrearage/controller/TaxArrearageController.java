package com.example.taxarrearage.controller;

import com.example.taxarrearage.dto.ApiResponse;
import com.example.taxarrearage.dto.GroupStatistic;
import com.example.taxarrearage.dto.OverMillionSummary;
import com.example.taxarrearage.dto.OverviewMetrics;
import com.example.taxarrearage.dto.PagedResult;
import com.example.taxarrearage.dto.TaxArrearageFilter;
import com.example.taxarrearage.model.TaxArrearage;
import com.example.taxarrearage.service.TaxArrearageService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaxArrearageController {

    private final TaxArrearageService taxArrearageService;

    @GetMapping("/dashboard/overview")
    public ApiResponse<OverviewMetrics> getOverview() {
        return ApiResponse.ok(taxArrearageService.getOverviewMetrics());
    }

    @GetMapping("/analytics/over-million/summary")
    public ApiResponse<OverMillionSummary> getOverMillionSummary() {
        return ApiResponse.ok(taxArrearageService.getOverMillionSummary());
    }

    @GetMapping("/analytics/status")
    public ApiResponse<List<GroupStatistic>> getStatusStatistics() {
        return ApiResponse.ok(taxArrearageService.getStatusStatistics());
    }

    @GetMapping("/analytics/project")
    public ApiResponse<List<GroupStatistic>> getProjectStatistics() {
        return ApiResponse.ok(taxArrearageService.getProjectStatistics());
    }

    @GetMapping("/tax-arrearages")
    public ApiResponse<PagedResult<TaxArrearage>> listTaxArrearages(@RequestParam(defaultValue = "1") int page,
                                                                    @RequestParam(defaultValue = "10") int size,
                                                                    @RequestParam(required = false) String sortField,
                                                                    @RequestParam(required = false) String sortOrder,
                                                                    @RequestParam(required = false) String keyword,
                                                                    @RequestParam(required = false) BigDecimal minPayableTaxAmount,
                                                                    @RequestParam(required = false) BigDecimal maxPayableTaxAmount,
                                                                    @RequestParam(required = false) String taxpayerStatus,
                                                                    @RequestParam(required = false) String taxpayerStatuses,
                                                                    @RequestParam(required = false) String budgetProject,
                                                                    @RequestParam(required = false) String budgetProjects,
                                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStartFrom,
                                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodStartTo,
                                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEndFrom,
                                                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodEndTo) {
        TaxArrearageFilter filter = new TaxArrearageFilter();
        filter.setKeyword(keyword);
        filter.setMinPayableTaxAmount(minPayableTaxAmount);
        filter.setMaxPayableTaxAmount(maxPayableTaxAmount);
        filter.setTaxpayerStatus(taxpayerStatus);
        filter.setTaxpayerStatuses(splitToList(taxpayerStatuses));
        filter.setBudgetProject(budgetProject);
        filter.setBudgetProjects(splitToList(budgetProjects));
        filter.setPeriodStartFrom(periodStartFrom);
        filter.setPeriodStartTo(periodStartTo);
        filter.setPeriodEndFrom(periodEndFrom);
        filter.setPeriodEndTo(periodEndTo);
        PagedResult<TaxArrearage> pageResult = taxArrearageService.getTaxArrearages(filter, page, size, sortField, sortOrder);
        return ApiResponse.ok(pageResult);
    }

    private List<String> splitToList(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toList());
    }
}
