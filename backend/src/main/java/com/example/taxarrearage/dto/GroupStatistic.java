package com.example.taxarrearage.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class GroupStatistic {
    private String key;
    private long count;
    private BigDecimal totalAmount;
    private double percentage;
}
