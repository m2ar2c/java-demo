package com.example.taxanalysis.dto;

import java.math.BigDecimal;

public class StatusAggregation {

    private String taxpayerStatus;
    private Long taxpayerCount;
    private BigDecimal totalArrearage;

    public StatusAggregation() {
    }

    public StatusAggregation(String taxpayerStatus, Long taxpayerCount, BigDecimal totalArrearage) {
        this.taxpayerStatus = taxpayerStatus;
        this.taxpayerCount = taxpayerCount;
        this.totalArrearage = totalArrearage;
    }

    public String getTaxpayerStatus() {
        return taxpayerStatus;
    }

    public void setTaxpayerStatus(String taxpayerStatus) {
        this.taxpayerStatus = taxpayerStatus;
    }

    public Long getTaxpayerCount() {
        return taxpayerCount;
    }

    public void setTaxpayerCount(Long taxpayerCount) {
        this.taxpayerCount = taxpayerCount;
    }

    public BigDecimal getTotalArrearage() {
        return totalArrearage;
    }

    public void setTotalArrearage(BigDecimal totalArrearage) {
        this.totalArrearage = totalArrearage;
    }
}
