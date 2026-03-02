package com.example.cloudjob4serviceproductmanagement.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("Financial_Product")
public class FinancialProduct {

    private Integer id;
    private String prdCode; // 产品代码


    private String prdName; // 产品名称


    private BigDecimal totPersonUseLimit; // 总个人使用限额


    private Date endDate; // 结束日期


    private BigDecimal totBookAmt; // 总预订金额


    private String yieId; // 收益率ID


    private String expMsg; // 扩展信息


    private String bmkMsg; // 基准信息


    private BigDecimal maxRetract; // 最大回撤


    private String expectedRateShowName; // 显示的预期收益率名称


    private String endLimitMode; // 结束限制模式


    private String taCode; // TA代码


    private BigDecimal adjustUseLimit; // 调整使用限额


    private Integer prdDeadlineSort; // 产品期限排序


    private String prdShortNameNew; // 新产品简称


    private String nowIssDate; // 当前发行日期


    private BigDecimal rateThirty; // 近30日年化收益率


    private String riskName; // 风险名称


    private String docPubUrl; // 文档URL


    private Date ipoStartDate; // 募集开始日期


    private String prdTemplate; // 产品模板


    private Byte displayType; // 显示类型


    private BigDecimal rateSeven; // 近7日年化收益率


    private Byte chosenFlag; // 精选标识


    private String prdSelectedComment; // 产品精选评论


    private Byte qualifyInvest; // 合格投资者标识


    private Byte status; // 状态


    private BigDecimal pfirstAmt; // 首次认购金额


    private String yieldName; // 收益名称


    private Byte riskLevel; // 风险等级


    private String currType; // 货币类型


    private String typeName; // 类型名称


    private BigDecimal totLimit; // 总限额


    private Byte ipoType; // 募集类型


    private Byte typeNo; // 类型编号


    private String protocolName; // 协议名称


    private BigDecimal limitBookAmt; // 限制预订金额


    private Byte redReadTimeFlag; // 赎回阅读时间标识


    private Byte prdClassify; // 产品分类


    private BigDecimal perUseLimit; // 每人使用限额


    private Byte purReadTimeFlag; // 购买阅读时间标识


    private Integer prdDeadlineSortInt; // 产品期限排序（整数）


    private String yieldMsg; // 收益信息


    private Byte expectedReturnSort; // 预期回报排序


    private String prdTransRuleTemplateId; // 产品交易规则模板ID

    private Date incomeDate; // 收益日期


    private String controlFinanceFlag; // 控制财务标识


    private String dubboName; // Dubbo名称


    private String prdShortName; // 产品简称


    private BigDecimal yieldNum; // 收益数值


    private String prdDeadlineShow; // 产品期限显示

    private Byte selfSelect; // 自选标识

    private String taName; // TA名称

    private Date ipoEndDate; // 募集结束日期

    private String prdNameNew; // 新产品名称

    private String prdLabel; // 产品标签

    private Date incomeEndDate; // 收益结束日期

    private String expectedRateShow; // 显示的预期收益率

    private Byte pledgeFlag; // 质押标识

    private Date createTime; // 创建时间

    private Date updateTime; // 更新时间

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPrdCode() {
        return prdCode;
    }

    public void setPrdCode(String prdCode) {
        this.prdCode = prdCode;
    }

    public String getPrdName() {
        return prdName;
    }

    public void setPrdName(String prdName) {
        this.prdName = prdName;
    }

    public BigDecimal getTotPersonUseLimit() {
        return totPersonUseLimit;
    }

    public void setTotPersonUseLimit(BigDecimal totPersonUseLimit) {
        this.totPersonUseLimit = totPersonUseLimit;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getTotBookAmt() {
        return totBookAmt;
    }

    public void setTotBookAmt(BigDecimal totBookAmt) {
        this.totBookAmt = totBookAmt;
    }

    public String getYieId() {
        return yieId;
    }

    public void setYieId(String yieId) {
        this.yieId = yieId;
    }

    public String getExpMsg() {
        return expMsg;
    }

    public void setExpMsg(String expMsg) {
        this.expMsg = expMsg;
    }

    public String getBmkMsg() {
        return bmkMsg;
    }

    public void setBmkMsg(String bmkMsg) {
        this.bmkMsg = bmkMsg;
    }

    public BigDecimal getMaxRetract() {
        return maxRetract;
    }

    public void setMaxRetract(BigDecimal maxRetract) {
        this.maxRetract = maxRetract;
    }

    public String getExpectedRateShowName() {
        return expectedRateShowName;
    }

    public void setExpectedRateShowName(String expectedRateShowName) {
        this.expectedRateShowName = expectedRateShowName;
    }

    public String getEndLimitMode() {
        return endLimitMode;
    }

    public void setEndLimitMode(String endLimitMode) {
        this.endLimitMode = endLimitMode;
    }

    public String getTaCode() {
        return taCode;
    }

    public void setTaCode(String taCode) {
        this.taCode = taCode;
    }

    public BigDecimal getAdjustUseLimit() {
        return adjustUseLimit;
    }

    public void setAdjustUseLimit(BigDecimal adjustUseLimit) {
        this.adjustUseLimit = adjustUseLimit;
    }

    public Integer getPrdDeadlineSort() {
        return prdDeadlineSort;
    }

    public void setPrdDeadlineSort(Integer prdDeadlineSort) {
        this.prdDeadlineSort = prdDeadlineSort;
    }

    public String getPrdShortNameNew() {
        return prdShortNameNew;
    }

    public void setPrdShortNameNew(String prdShortNameNew) {
        this.prdShortNameNew = prdShortNameNew;
    }

    public String getNowIssDate() {
        return nowIssDate;
    }

    public void setNowIssDate(String nowIssDate) {
        this.nowIssDate = nowIssDate;
    }

    public BigDecimal getRateThirty() {
        return rateThirty;
    }

    public void setRateThirty(BigDecimal rateThirty) {
        this.rateThirty = rateThirty;
    }

    public String getRiskName() {
        return riskName;
    }

    public void setRiskName(String riskName) {
        this.riskName = riskName;
    }

    public String getDocPubUrl() {
        return docPubUrl;
    }

    public void setDocPubUrl(String docPubUrl) {
        this.docPubUrl = docPubUrl;
    }

    public Date getIpoStartDate() {
        return ipoStartDate;
    }

    public void setIpoStartDate(Date ipoStartDate) {
        this.ipoStartDate = ipoStartDate;
    }

    public String getPrdTemplate() {
        return prdTemplate;
    }

    public void setPrdTemplate(String prdTemplate) {
        this.prdTemplate = prdTemplate;
    }

    public Byte getDisplayType() {
        return displayType;
    }

    public void setDisplayType(Byte displayType) {
        this.displayType = displayType;
    }

    public BigDecimal getRateSeven() {
        return rateSeven;
    }

    public void setRateSeven(BigDecimal rateSeven) {
        this.rateSeven = rateSeven;
    }

    public Byte getChosenFlag() {
        return chosenFlag;
    }

    public void setChosenFlag(Byte chosenFlag) {
        this.chosenFlag = chosenFlag;
    }

    public String getPrdSelectedComment() {
        return prdSelectedComment;
    }

    public void setPrdSelectedComment(String prdSelectedComment) {
        this.prdSelectedComment = prdSelectedComment;
    }

    public Byte getQualifyInvest() {
        return qualifyInvest;
    }

    public void setQualifyInvest(Byte qualifyInvest) {
        this.qualifyInvest = qualifyInvest;
    }

    public Byte getStatus() {
        return status;
    }

    public void setStatus(Byte status) {
        this.status = status;
    }

    public BigDecimal getPfirstAmt() {
        return pfirstAmt;
    }

    public void setPfirstAmt(BigDecimal pfirstAmt) {
        this.pfirstAmt = pfirstAmt;
    }

    public String getYieldName() {
        return yieldName;
    }

    public void setYieldName(String yieldName) {
        this.yieldName = yieldName;
    }

    public Byte getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(Byte riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getCurrType() {
        return currType;
    }

    public void setCurrType(String currType) {
        this.currType = currType;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public BigDecimal getTotLimit() {
        return totLimit;
    }

    public void setTotLimit(BigDecimal totLimit) {
        this.totLimit = totLimit;
    }

    public Byte getIpoType() {
        return ipoType;
    }

    public void setIpoType(Byte ipoType) {
        this.ipoType = ipoType;
    }

    public Byte getTypeNo() {
        return typeNo;
    }

    public void setTypeNo(Byte typeNo) {
        this.typeNo = typeNo;
    }

    public String getProtocolName() {
        return protocolName;
    }

    public void setProtocolName(String protocolName) {
        this.protocolName = protocolName;
    }

    public BigDecimal getLimitBookAmt() {
        return limitBookAmt;
    }

    public void setLimitBookAmt(BigDecimal limitBookAmt) {
        this.limitBookAmt = limitBookAmt;
    }

    public Byte getRedReadTimeFlag() {
        return redReadTimeFlag;
    }

    public void setRedReadTimeFlag(Byte redReadTimeFlag) {
        this.redReadTimeFlag = redReadTimeFlag;
    }

    public Byte getPrdClassify() {
        return prdClassify;
    }

    public void setPrdClassify(Byte prdClassify) {
        this.prdClassify = prdClassify;
    }

    public BigDecimal getPerUseLimit() {
        return perUseLimit;
    }

    public void setPerUseLimit(BigDecimal perUseLimit) {
        this.perUseLimit = perUseLimit;
    }

    public Byte getPurReadTimeFlag() {
        return purReadTimeFlag;
    }

    public void setPurReadTimeFlag(Byte purReadTimeFlag) {
        this.purReadTimeFlag = purReadTimeFlag;
    }

    public Integer getPrdDeadlineSortInt() {
        return prdDeadlineSortInt;
    }

    public void setPrdDeadlineSortInt(Integer prdDeadlineSortInt) {
        this.prdDeadlineSortInt = prdDeadlineSortInt;
    }

    public String getYieldMsg() {
        return yieldMsg;
    }

    public void setYieldMsg(String yieldMsg) {
        this.yieldMsg = yieldMsg;
    }

    public Byte getExpectedReturnSort() {
        return expectedReturnSort;
    }

    public void setExpectedReturnSort(Byte expectedReturnSort) {
        this.expectedReturnSort = expectedReturnSort;
    }

    public String getPrdTransRuleTemplateId() {
        return prdTransRuleTemplateId;
    }

    public void setPrdTransRuleTemplateId(String prdTransRuleTemplateId) {
        this.prdTransRuleTemplateId = prdTransRuleTemplateId;
    }

    public Date getIncomeDate() {
        return incomeDate;
    }

    public void setIncomeDate(Date incomeDate) {
        this.incomeDate = incomeDate;
    }

    public String getControlFinanceFlag() {
        return controlFinanceFlag;
    }

    public void setControlFinanceFlag(String controlFinanceFlag) {
        this.controlFinanceFlag = controlFinanceFlag;
    }

    public String getDubboName() {
        return dubboName;
    }

    public void setDubboName(String dubboName) {
        this.dubboName = dubboName;
    }

    public String getPrdShortName() {
        return prdShortName;
    }

    public void setPrdShortName(String prdShortName) {
        this.prdShortName = prdShortName;
    }

    public BigDecimal getYieldNum() {
        return yieldNum;
    }

    public void setYieldNum(BigDecimal yieldNum) {
        this.yieldNum = yieldNum;
    }

    public String getPrdDeadlineShow() {
        return prdDeadlineShow;
    }

    public void setPrdDeadlineShow(String prdDeadlineShow) {
        this.prdDeadlineShow = prdDeadlineShow;
    }

    public Byte getSelfSelect() {
        return selfSelect;
    }

    public void setSelfSelect(Byte selfSelect) {
        this.selfSelect = selfSelect;
    }

    public String getTaName() {
        return taName;
    }

    public void setTaName(String taName) {
        this.taName = taName;
    }

    public Date getIpoEndDate() {
        return ipoEndDate;
    }

    public void setIpoEndDate(Date ipoEndDate) {
        this.ipoEndDate = ipoEndDate;
    }

    public String getPrdNameNew() {
        return prdNameNew;
    }

    public void setPrdNameNew(String prdNameNew) {
        this.prdNameNew = prdNameNew;
    }

    public String getPrdLabel() {
        return prdLabel;
    }

    public void setPrdLabel(String prdLabel) {
        this.prdLabel = prdLabel;
    }

    public Date getIncomeEndDate() {
        return incomeEndDate;
    }

    public void setIncomeEndDate(Date incomeEndDate) {
        this.incomeEndDate = incomeEndDate;
    }

    public String getExpectedRateShow() {
        return expectedRateShow;
    }

    public void setExpectedRateShow(String expectedRateShow) {
        this.expectedRateShow = expectedRateShow;
    }

    public Byte getPledgeFlag() {
        return pledgeFlag;
    }

    public void setPledgeFlag(Byte pledgeFlag) {
        this.pledgeFlag = pledgeFlag;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }


    // Getters and Setters
    // ...
}