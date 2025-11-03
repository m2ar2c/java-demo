package com.example.taxarrearage.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class TaxArrearageFilter {
    private String keyword;
    private BigDecimal minPayableTaxAmount;
    private BigDecimal maxPayableTaxAmount;
    private String taxpayerStatus;
    private List<String> taxpayerStatuses;
    private String budgetProject;
    private List<String> budgetProjects;
    private LocalDate periodStartFrom;
    private LocalDate periodStartTo;
    private LocalDate periodEndFrom;
    private LocalDate periodEndTo;
}
