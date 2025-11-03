package com.example.taxarrearage.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class OverMillionSummary {
    private long taxpayerCount;
    private BigDecimal totalArrearageAmount;
}
