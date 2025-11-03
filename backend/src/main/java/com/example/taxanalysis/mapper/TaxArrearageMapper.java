package com.example.taxanalysis.mapper;

import com.example.taxanalysis.dto.HighRiskTaxpayer;
import com.example.taxanalysis.dto.ProjectAggregation;
import com.example.taxanalysis.dto.StatusAggregation;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TaxArrearageMapper {

    BigDecimal sumPayableTaxAmount();

    Long countDistinctTaxpayers();

    Long countDistinctProjects();

    Long countDistinctStatuses();

    Long countHighRiskTaxpayers(@Param("threshold") BigDecimal threshold);

    List<HighRiskTaxpayer> selectHighRiskTaxpayers(@Param("threshold") BigDecimal threshold);

    List<StatusAggregation> selectStatusAggregation();

    List<ProjectAggregation> selectProjectAggregation();
}
