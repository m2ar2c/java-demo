package com.example.taxarrearage.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class OverviewMetrics {
    private long totalTaxpayers;
    private BigDecimal totalArrearageAmount;
    private long overMillionTaxpayers;
    private BigDecimal overMillionArrearageAmount;
    private List<GroupStatistic> statusStatistics;
    private List<GroupStatistic> projectStatistics;
    private List<TopTaxpayer> topTaxpayers;

    @Data
    @Builder
    public static class TopTaxpayer {
        private String taxpayerName;
        private BigDecimal payableTaxAmount;
        private String taxpayerStatus;
    }
}
