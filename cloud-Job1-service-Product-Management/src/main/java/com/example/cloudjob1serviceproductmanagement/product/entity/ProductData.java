package com.example.cloudjob1serviceproductmanagement.product.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class ProductData {
    private Integer id;
    private String productCode;
    private String productName;
    private Integer productTypeId;
    private Integer productDurationId;
    private Integer riskLevelId;
    private Integer currencyTypeId;
    private BigDecimal startingAmount;
    private BigDecimal unitNetValue;
    private BigDecimal accumulatedNetValue;
    private String registrationCode;
    private String productManager;
    private Integer operationModeId;
    private Integer fundraisingMethodId;
    private Integer investorScopeId;
    private String performanceBenchmark;
    private Date fundraisingStartDate;
    private Date fundraisingEndDate;
    private Date establishmentDate;
    private Date expiryDate;
    private Date nextOpenDate;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getProductTypeId() {
        return productTypeId;
    }

    public void setProductTypeId(Integer productTypeId) {
        this.productTypeId = productTypeId;
    }

    public Integer getProductDurationId() {
        return productDurationId;
    }

    public void setProductDurationId(Integer productDurationId) {
        this.productDurationId = productDurationId;
    }

    public Integer getRiskLevelId() {
        return riskLevelId;
    }

    public void setRiskLevelId(Integer riskLevelId) {
        this.riskLevelId = riskLevelId;
    }

    public Integer getCurrencyTypeId() {
        return currencyTypeId;
    }

    public void setCurrencyTypeId(Integer currencyTypeId) {
        this.currencyTypeId = currencyTypeId;
    }

    public BigDecimal getStartingAmount() {
        return startingAmount;
    }

    public void setStartingAmount(BigDecimal startingAmount) {
        this.startingAmount = startingAmount;
    }

    public BigDecimal getUnitNetValue() {
        return unitNetValue;
    }

    public void setUnitNetValue(BigDecimal unitNetValue) {
        this.unitNetValue = unitNetValue;
    }

    public BigDecimal getAccumulatedNetValue() {
        return accumulatedNetValue;
    }

    public void setAccumulatedNetValue(BigDecimal accumulatedNetValue) {
        this.accumulatedNetValue = accumulatedNetValue;
    }

    public String getRegistrationCode() {
        return registrationCode;
    }

    public void setRegistrationCode(String registrationCode) {
        this.registrationCode = registrationCode;
    }

    public String getProductManager() {
        return productManager;
    }

    public void setProductManager(String productManager) {
        this.productManager = productManager;
    }

    public Integer getOperationModeId() {
        return operationModeId;
    }

    public void setOperationModeId(Integer operationModeId) {
        this.operationModeId = operationModeId;
    }

    public Integer getFundraisingMethodId() {
        return fundraisingMethodId;
    }

    public void setFundraisingMethodId(Integer fundraisingMethodId) {
        this.fundraisingMethodId = fundraisingMethodId;
    }

    public Integer getInvestorScopeId() {
        return investorScopeId;
    }

    public void setInvestorScopeId(Integer investorScopeId) {
        this.investorScopeId = investorScopeId;
    }

    public String getPerformanceBenchmark() {
        return performanceBenchmark;
    }

    public void setPerformanceBenchmark(String performanceBenchmark) {
        this.performanceBenchmark = performanceBenchmark;
    }

    public Date getFundraisingStartDate() {
        return fundraisingStartDate;
    }

    public void setFundraisingStartDate(Date fundraisingStartDate) {
        this.fundraisingStartDate = fundraisingStartDate;
    }

    public Date getFundraisingEndDate() {
        return fundraisingEndDate;
    }

    public void setFundraisingEndDate(Date fundraisingEndDate) {
        this.fundraisingEndDate = fundraisingEndDate;
    }

    public Date getEstablishmentDate() {
        return establishmentDate;
    }

    public void setEstablishmentDate(Date establishmentDate) {
        this.establishmentDate = establishmentDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Date getNextOpenDate() {
        return nextOpenDate;
    }

    public void setNextOpenDate(Date nextOpenDate) {
        this.nextOpenDate = nextOpenDate;
    }
}