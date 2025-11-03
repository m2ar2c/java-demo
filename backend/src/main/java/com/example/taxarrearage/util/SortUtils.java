package com.example.taxarrearage.util;

import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SortUtils {

    private static final Map<String, String> SORT_FIELD_MAPPINGS = new HashMap<>();

    static {
        SORT_FIELD_MAPPINGS.put("payableTaxAmount", "payable_tax_amount");
        SORT_FIELD_MAPPINGS.put("paymentRegistrationDate", "payment_registration_date");
        SORT_FIELD_MAPPINGS.put("taxPeriodStart", "tax_period_start");
        SORT_FIELD_MAPPINGS.put("taxPeriodEnd", "tax_period_end");
        SORT_FIELD_MAPPINGS.put("paymentDeadline", "payment_deadline");
        SORT_FIELD_MAPPINGS.put("createTime", "create_time");
        SORT_FIELD_MAPPINGS.put("updateTime", "update_time");
    }

    private SortUtils() {
    }

    public static Optional<String> resolveOrderBy(String sortField, String sortOrder) {
        if (!StringUtils.hasText(sortField)) {
            return Optional.empty();
        }
        String column = SORT_FIELD_MAPPINGS.get(sortField);
        if (column == null) {
            return Optional.empty();
        }
        String direction = "desc";
        if ("asc".equalsIgnoreCase(sortOrder)) {
            direction = "asc";
        }
        return Optional.of(column + " " + direction);
    }
}
