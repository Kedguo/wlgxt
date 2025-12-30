package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 风控评估记录实体类
 * 用于存储每次风控评估的结果和详细信息
 */
@Data
@TableName("risk_evaluation_record")
public class RiskEvaluationRecord {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 企业ID
     */
    private Long enterpriseId;
    
    /**
     * 风控标准ID
     */
    private Long standardId;
    
    /**
     * 评估总分
     */
    private Integer totalScore;
    
    /**
     * 评估结果：1-通过，2-不通过，3-需人工审核
     */
    private Integer evaluationResult;
    
    /**
     * 评估状态：1-待评估，2-评估中，3-已完成，4-评估失败
     */
    private Integer evaluationStatus;
    
    /**
     * 评估时间
     */
    private LocalDateTime evaluationTime;
    
    /**
     * AI评估报告
     */
    private String aiReport;
    
    /**
     * 人工审核状态：0-待审核，1-审核通过，2-审核拒绝
     */
    private Integer auditStatus;
    
    /**
     * 审核人
     */
    private String auditor;
    
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    
    /**
     * 审核意见
     */
    private String auditOpinion;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}