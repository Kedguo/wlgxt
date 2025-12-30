package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 企业信息实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("enterprise")
public class Enterprise implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 企业ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * 统一社会信用代码
     */
    private String unifiedSocialCreditCode;

    /**
     * 法人姓名
     */
    private String legalPerson;

    /**
     * 法人身份证号
     */
    private String legalPersonIdCard;

    /**
     * 营业执照图片URL
     */
    private String businessLicenseUrl;

    /**
     * 法人身份证正面URL
     */
    private String idCardFrontUrl;

    /**
     * 法人身份证反面URL
     */
    private String idCardBackUrl;

    /**
     * 开户许可证URL
     */
    private String accountPermitUrl;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 银行账号
     */
    private String bankAccount;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系人电话
     */
    private String contactPhone;

    /**
     * 联系人邮箱
     */
    private String contactEmail;

    /**
     * 状态：0-待审核，1-审核通过，2-审核拒绝
     */
    private Integer status;

    /**
     * 公司介绍
     */
    private String companyIntroduction;

    /**
     * 公司介绍PDF URL
     */
    @TableField("company_introduction_pdf_url")
    private String companyIntroductionPdfUrl;

    /**
     * 灵活用工场景
     */
    private String flexibleEmploymentScenario;

    /**
     * 门头照片URL（JSON数组）
     */
    private String storeFrontPhotoUrls;

    /**
     * 办公场景照片URL（JSON数组）
     */
    private String officePhotoUrls;

    /**
     * 社保人数
     */
    private Integer socialSecurityNumber;

    /**
     * 上下游发票图片URL（JSON数组）
     */
    private String invoicePhotoUrls;

    /**
     * 上下游合同PDF URL
     */
    private String contractPdfUrl;

    /**
     * 系统操作人电话
     */
    private String operatorPhone;

    /**
     * 系统操作人手机
     */
    private String operatorMobile;

    /**
     * 系统操作人邮箱
     */
    private String operatorEmail;

    /**
     * 票目需求
     */
    private String invoiceItemDemand;

    /**
     * 发票类型：1-专票，2-普票（JSON数组）
     */
    private String invoiceType;

    /**
     * 是否需要资质：0-不需要，1-需要
     */
    private Integer needQualification;

    /**
     * 人员资质要求（如有）
     */
    private String qualificationRequirements;

    /**
     * 月度总体量
     */
    private String monthlyTotalVolume;

    /**
     * 每人每月收入区间
     */
    private String perPersonMonthlyIncome;

    /**
     * 申请日期
     */
    private LocalDate applicationDate;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * AI招募匹配授权状态：0-未授权，1-已授权
     */
    private Integer aiRecruitmentAuthorized;
    
    /**
     * 系统登录账号
     */
    private String loginAccount;
    
    /**
     * 系统登录密码
     */
    private String loginPassword;
    
    /**
     * 客户端登录链接
     */
    private String clientLoginUrl;

    // 手动添加缺失的setter方法
    public void setCompanyIntroductionPdfUrl(String companyIntroductionPdfUrl) {
        this.companyIntroductionPdfUrl = companyIntroductionPdfUrl;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }
}