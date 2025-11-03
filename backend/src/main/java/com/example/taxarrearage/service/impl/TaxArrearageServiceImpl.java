package com.example.taxarrearage.service.impl;

import com.example.taxarrearage.dto.GroupAggregation;
import com.example.taxarrearage.dto.GroupStatistic;
import com.example.taxarrearage.dto.OverMillionSummary;
import com.example.taxarrearage.dto.OverviewMetrics;
import com.example.taxarrearage.dto.PagedResult;
import com.example.taxarrearage.dto.TaxArrearageFilter;
import com.example.taxarrearage.mapper.TaxArrearageMapper;
import com.example.taxarrearage.model.TaxArrearage;
import com.example.taxarrearage.service.TaxArrearageService;
import com.example.taxarrearage.util.SortUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaxArrearageServiceImpl implements TaxArrearageService {

    private final TaxArrearageMapper taxArrearageMapper;

    @Override
    public PagedResult<TaxArrearage> getTaxArrearages(TaxArrearageFilter filter,
                                                      int page,
                                                      int size,
                                                      String sortField,
                                                      String sortOrder) {
        TaxArrearageFilter effectiveFilter = Optional.ofNullable(filter).orElseGet(TaxArrearageFilter::new);
        int pageNumber = Math.max(page, 1);
        int pageSize = Math.min(Math.max(size, 1), 200);
        long offset = (long) (pageNumber - 1) * pageSize;
        String orderBy = SortUtils.resolveOrderBy(sortField, sortOrder)
                .orElse("payable_tax_amount DESC");
        List<TaxArrearage> records = taxArrearageMapper.selectTaxArrearages(effectiveFilter, orderBy, offset, pageSize);
        long total = taxArrearageMapper.countTaxArrearages(effectiveFilter);
        return new PagedResult<>(total, pageNumber, pageSize, records);
    }

    @Override
    @Cacheable(value = "overview", key = "'metrics'")
    public OverviewMetrics getOverviewMetrics() {
        long totalCount = taxArrearageMapper.countTaxArrearages(null);
        BigDecimal totalAmount = defaultAmount(taxArrearageMapper.sumPayableTaxAmount(null));

        GroupAggregation overMillionAggregation = taxArrearageMapper.groupByOverMillion().stream().findFirst()
                .orElseGet(() -> {
                    GroupAggregation empty = new GroupAggregation();
                    empty.setKey("超过100万");
                    empty.setCount(0L);
                    empty.setTotalAmount(BigDecimal.ZERO);
                    return empty;
                });

        List<GroupStatistic> statusStats = decorateWithPercentage(taxArrearageMapper.groupByTaxpayerStatus(), totalAmount);
        List<GroupStatistic> projectStats = decorateWithPercentage(limitAggregations(taxArrearageMapper.groupByBudgetProject(), 10), totalAmount);

        List<OverviewMetrics.TopTaxpayer> topTaxpayers = taxArrearageMapper.selectTopTaxpayers(10).stream()
                .map(item -> OverviewMetrics.TopTaxpayer.builder()
                        .taxpayerName(item.getTaxpayerName())
                        .payableTaxAmount(defaultAmount(item.getPayableTaxAmount()))
                        .taxpayerStatus(item.getTaxpayerStatus())
                        .build())
                .collect(Collectors.toList());

        return OverviewMetrics.builder()
                .totalTaxpayers(totalCount)
                .totalArrearageAmount(totalAmount)
                .overMillionTaxpayers(overMillionAggregation.getCount())
                .overMillionArrearageAmount(defaultAmount(overMillionAggregation.getTotalAmount()))
                .statusStatistics(statusStats)
                .projectStatistics(projectStats)
                .topTaxpayers(topTaxpayers)
                .build();
    }

    @Override
    @Cacheable(value = "overview", key = "'over-million-summary'")
    public OverMillionSummary getOverMillionSummary() {
        GroupAggregation aggregation = taxArrearageMapper.groupByOverMillion().stream().findFirst().orElse(null);
        if (aggregation == null) {
            return OverMillionSummary.builder()
                    .taxpayerCount(0L)
                    .totalArrearageAmount(BigDecimal.ZERO)
                    .build();
        }
        return OverMillionSummary.builder()
                .taxpayerCount(aggregation.getCount())
                .totalArrearageAmount(defaultAmount(aggregation.getTotalAmount()))
                .build();
    }

    @Override
    @Cacheable(value = "overview", key = "'status-statistics'")
    public List<GroupStatistic> getStatusStatistics() {
        BigDecimal totalAmount = defaultAmount(taxArrearageMapper.sumPayableTaxAmount(null));
        return decorateWithPercentage(taxArrearageMapper.groupByTaxpayerStatus(), totalAmount);
    }

    @Override
    @Cacheable(value = "overview", key = "'project-statistics'")
    public List<GroupStatistic> getProjectStatistics() {
        BigDecimal totalAmount = defaultAmount(taxArrearageMapper.sumPayableTaxAmount(null));
        return decorateWithPercentage(taxArrearageMapper.groupByBudgetProject(), totalAmount);
    }

    private List<GroupStatistic> decorateWithPercentage(List<GroupAggregation> aggregations, BigDecimal denominator) {
        if (CollectionUtils.isEmpty(aggregations)) {
            return Collections.emptyList();
        }
        BigDecimal safeDenominator = denominator == null ? BigDecimal.ZERO : denominator;
        return aggregations.stream()
                .map(item -> GroupStatistic.builder()
                        .key(item.getKey())
                        .count(item.getCount())
                        .totalAmount(defaultAmount(item.getTotalAmount()))
                        .percentage(item.getTotalAmount() == null || safeDenominator.compareTo(BigDecimal.ZERO) == 0
                                ? 0d
                                : item.getTotalAmount().divide(safeDenominator, 4, RoundingMode.HALF_UP).doubleValue())
                        .build())
                .collect(Collectors.toList());
    }

    private List<GroupAggregation> limitAggregations(List<GroupAggregation> aggregations, int limit) {
        if (aggregations == null) {
            return Collections.emptyList();
        }
        return aggregations.stream().limit(limit).collect(Collectors.toList());
    }

    private BigDecimal defaultAmount(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
