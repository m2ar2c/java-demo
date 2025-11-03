package com.example.taxarrearage.model;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaxArrearage {
    private Integer id;
    private String registrationNumber;
    private String taxpayerId;
    private String taxpayerName;
    private LocalDate paymentRegistrationDate;
    private String originalTaxOfficer;
    private String paymentCertificateType;
    private String budgetProject;
    private String budgetItem;
    private String detailItem;
    private BigDecimal payableTaxAmount;
    private LocalDate taxPeriodStart;
    private LocalDate taxPeriodEnd;
    private LocalDate paymentDeadline;
    private String registrationAuthority;
    private String industry;
    private String paymentStatus;
    private String streetTown;
    private String adjustmentType;
    private String taxAttribute;
    private String declarationAttribute;
    private String operationType;
    private String checkAttribute;
    private String declarationMethod;
    private String taxAuthorityBranch;
    private String taxAuthorityName;
    private String recorder;
    private String immediateRefundFlag;
    private String paymentCertificateNumber;
    private String contactMethod;
    private String taxType;
    private String taxpayerStatus;
    private String taxProcessingType;
    private String investmentInfo;
    private String taxAuthorityFullName;
    private String currentTaxOfficer;
    private String legalRepresentative;
    private String legalRepresentativeId;
    private String businessAddress;
    private String registrationAddress;
    private String createBy;
    private LocalDateTime createTime;
    private String updateBy;
    private LocalDateTime updateTime;
    private String remark;
}
