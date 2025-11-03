package com.example.taxanalysis.service;

import com.example.taxanalysis.dto.HighRiskTaxpayer;
import com.example.taxanalysis.dto.OverviewStatistics;
import com.example.taxanalysis.dto.ProjectAggregation;
import com.example.taxanalysis.dto.StatusAggregation;

import java.math.BigDecimal;
import java.util.List;

public interface TaxDashboardService {

    OverviewStatistics getOverviewStatistics(BigDecimal highRiskThreshold);

    List<HighRiskTaxpayer> getHighRiskTaxpayers(BigDecimal threshold);

    List<StatusAggregation> getStatusAggregation();

    List<ProjectAggregation> getProjectAggregation();
}
