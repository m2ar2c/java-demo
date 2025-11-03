package com.example.taxarrearage.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GroupAggregation {
    private String key;
    private long count;
    private BigDecimal totalAmount;
}
