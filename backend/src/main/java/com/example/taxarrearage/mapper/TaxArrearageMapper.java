package com.example.taxarrearage.mapper;

import com.example.taxarrearage.dto.GroupAggregation;
import com.example.taxarrearage.dto.TaxArrearageFilter;
import com.example.taxarrearage.model.TaxArrearage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface TaxArrearageMapper {

    List<TaxArrearage> selectTaxArrearages(@Param("filter") TaxArrearageFilter filter,
                                           @Param("orderBy") String orderBy,
                                           @Param("offset") long offset,
                                           @Param("limit") int limit);

    long countTaxArrearages(@Param("filter") TaxArrearageFilter filter);

    BigDecimal sumPayableTaxAmount(@Param("filter") TaxArrearageFilter filter);

    List<GroupAggregation> groupByTaxpayerStatus();

    List<GroupAggregation> groupByBudgetProject();

    List<GroupAggregation> groupByOverMillion();

    List<TaxArrearage> selectTopTaxpayers(@Param("size") int size);
}
