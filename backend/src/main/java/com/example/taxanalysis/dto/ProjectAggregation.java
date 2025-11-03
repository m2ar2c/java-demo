package com.example.taxanalysis.dto;

import java.math.BigDecimal;

public class ProjectAggregation {

    private String budgetProject;
    private Long taxpayerCount;
    private BigDecimal totalArrearage;

    public ProjectAggregation() {
    }

    public ProjectAggregation(String budgetProject, Long taxpayerCount, BigDecimal totalArrearage) {
        this.budgetProject = budgetProject;
        this.taxpayerCount = taxpayerCount;
        this.totalArrearage = totalArrearage;
    }

    public String getBudgetProject() {
        return budgetProject;
    }

    public void setBudgetProject(String budgetProject) {
        this.budgetProject = budgetProject;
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
