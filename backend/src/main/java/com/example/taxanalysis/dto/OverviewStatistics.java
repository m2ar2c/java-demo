package com.example.taxanalysis.dto;

import java.math.BigDecimal;

public class OverviewStatistics {

    private BigDecimal totalArrearage;
    private Long taxpayerCount;
    private Long highRiskTaxpayerCount;
    private Long projectCount;
    private Long statusCount;

    public OverviewStatistics() {
    }

    public OverviewStatistics(BigDecimal totalArrearage, Long taxpayerCount, Long highRiskTaxpayerCount,
                              Long projectCount, Long statusCount) {
        this.totalArrearage = totalArrearage;
        this.taxpayerCount = taxpayerCount;
        this.highRiskTaxpayerCount = highRiskTaxpayerCount;
        this.projectCount = projectCount;
        this.statusCount = statusCount;
    }

    public BigDecimal getTotalArrearage() {
        return totalArrearage;
    }

    public void setTotalArrearage(BigDecimal totalArrearage) {
        this.totalArrearage = totalArrearage;
    }

    public Long getTaxpayerCount() {
        return taxpayerCount;
    }

    public void setTaxpayerCount(Long taxpayerCount) {
        this.taxpayerCount = taxpayerCount;
    }

    public Long getHighRiskTaxpayerCount() {
        return highRiskTaxpayerCount;
    }

    public void setHighRiskTaxpayerCount(Long highRiskTaxpayerCount) {
        this.highRiskTaxpayerCount = highRiskTaxpayerCount;
    }

    public Long getProjectCount() {
        return projectCount;
    }

    public void setProjectCount(Long projectCount) {
        this.projectCount = projectCount;
    }

    public Long getStatusCount() {
        return statusCount;
    }

    public void setStatusCount(Long statusCount) {
        this.statusCount = statusCount;
    }
}
