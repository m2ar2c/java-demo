package com.example.taxanalysis.dto;

import java.math.BigDecimal;

public class HighRiskTaxpayer {

    private String taxpayerId;
    private String taxpayerName;
    private String taxpayerStatus;
    private BigDecimal totalArrearage;
    private Long recordCount;

    public HighRiskTaxpayer() {
    }

    public HighRiskTaxpayer(String taxpayerId, String taxpayerName, String taxpayerStatus,
                             BigDecimal totalArrearage, Long recordCount) {
        this.taxpayerId = taxpayerId;
        this.taxpayerName = taxpayerName;
        this.taxpayerStatus = taxpayerStatus;
        this.totalArrearage = totalArrearage;
        this.recordCount = recordCount;
    }

    public String getTaxpayerId() {
        return taxpayerId;
    }

    public void setTaxpayerId(String taxpayerId) {
        this.taxpayerId = taxpayerId;
    }

    public String getTaxpayerName() {
        return taxpayerName;
    }

    public void setTaxpayerName(String taxpayerName) {
        this.taxpayerName = taxpayerName;
    }

    public String getTaxpayerStatus() {
        return taxpayerStatus;
    }

    public void setTaxpayerStatus(String taxpayerStatus) {
        this.taxpayerStatus = taxpayerStatus;
    }

    public BigDecimal getTotalArrearage() {
        return totalArrearage;
    }

    public void setTotalArrearage(BigDecimal totalArrearage) {
        this.totalArrearage = totalArrearage;
    }

    public Long getRecordCount() {
        return recordCount;
    }

    public void setRecordCount(Long recordCount) {
        this.recordCount = recordCount;
    }
}
