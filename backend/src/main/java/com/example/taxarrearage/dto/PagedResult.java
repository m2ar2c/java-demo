package com.example.taxarrearage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PagedResult<T> {
    private long total;
    private int page;
    private int size;
    private List<T> records;
}
