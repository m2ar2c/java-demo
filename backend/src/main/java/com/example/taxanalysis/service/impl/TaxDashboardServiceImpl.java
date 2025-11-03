package com.example.taxanalysis.service.impl;

import com.example.taxanalysis.dto.HighRiskTaxpayer;
import com.example.taxanalysis.dto.OverviewStatistics;
import com.example.taxanalysis.dto.ProjectAggregation;
import com.example.taxanalysis.dto.StatusAggregation;
import com.example.taxanalysis.mapper.TaxArrearageMapper;
import com.example.taxanalysis.service.TaxDashboardService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class TaxDashboardServiceImpl implements TaxDashboardService {

    private static final BigDecimal DEFAULT_HIGH_RISK_THRESHOLD = BigDecimal.valueOf(1_000_000L);

    private final TaxArrearageMapper taxArrearageMapper;

    public TaxDashboardServiceImpl(TaxArrearageMapper taxArrearageMapper) {
        this.taxArrearageMapper = taxArrearageMapper;
    }

    @Override
    public OverviewStatistics getOverviewStatistics(BigDecimal highRiskThreshold) {
        BigDecimal threshold = Optional.ofNullable(highRiskThreshold).orElse(DEFAULT_HIGH_RISK_THRESHOLD);
        BigDecimal totalArrearage = Optional.ofNullable(taxArrearageMapper.sumPayableTaxAmount()).orElse(BigDecimal.ZERO);
        Long taxpayerCount = Optional.ofNullable(taxArrearageMapper.countDistinctTaxpayers()).orElse(0L);
        Long projectCount = Optional.ofNullable(taxArrearageMapper.countDistinctProjects()).orElse(0L);
        Long statusCount = Optional.ofNullable(taxArrearageMapper.countDistinctStatuses()).orElse(0L);
        Long highRiskTaxpayerCount = Optional.ofNullable(taxArrearageMapper.countHighRiskTaxpayers(threshold)).orElse(0L);
        return new OverviewStatistics(totalArrearage, taxpayerCount, highRiskTaxpayerCount, projectCount, statusCount);
    }

    @Override
    public List<HighRiskTaxpayer> getHighRiskTaxpayers(BigDecimal threshold) {
        BigDecimal actualThreshold = Optional.ofNullable(threshold).orElse(DEFAULT_HIGH_RISK_THRESHOLD);
        List<HighRiskTaxpayer> taxpayers = taxArrearageMapper.selectHighRiskTaxpayers(actualThreshold);
        return taxpayers == null ? Collections.emptyList() : taxpayers;
    }

    @Override
    public List<StatusAggregation> getStatusAggregation() {
        List<StatusAggregation> aggregation = taxArrearageMapper.selectStatusAggregation();
        return aggregation == null ? Collections.emptyList() : aggregation;
    }

    @Override
    public List<ProjectAggregation> getProjectAggregation() {
        List<ProjectAggregation> aggregation = taxArrearageMapper.selectProjectAggregation();
        return aggregation == null ? Collections.emptyList() : aggregation;
    }
}
