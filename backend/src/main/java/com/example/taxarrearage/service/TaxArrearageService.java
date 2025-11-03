package com.example.taxarrearage.service;

import com.example.taxarrearage.dto.GroupStatistic;
import com.example.taxarrearage.dto.OverMillionSummary;
import com.example.taxarrearage.dto.OverviewMetrics;
import com.example.taxarrearage.dto.PagedResult;
import com.example.taxarrearage.dto.TaxArrearageFilter;
import com.example.taxarrearage.model.TaxArrearage;

import java.util.List;

public interface TaxArrearageService {

    PagedResult<TaxArrearage> getTaxArrearages(TaxArrearageFilter filter,
                                                int page,
                                                int size,
                                                String sortField,
                                                String sortOrder);

    OverviewMetrics getOverviewMetrics();

    OverMillionSummary getOverMillionSummary();

    List<GroupStatistic> getStatusStatistics();

    List<GroupStatistic> getProjectStatistics();
}
