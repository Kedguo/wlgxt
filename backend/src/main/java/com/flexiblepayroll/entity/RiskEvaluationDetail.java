package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 风控评估详情实体类
 * 用于存储每次风控评估的详细评分项目
 */
@Data
@TableName("risk_evaluation_detail")
public class RiskEvaluationDetail {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 评估记录ID
     */
    private Long evaluationId;
    
    /**
     * 评分规则ID
     */
    private Long ruleId;
    
    /**
     * 规则名称
     */
    private String ruleName;
    
    /**
     * 规则类型
     */
    private Integer ruleType;
    
    /**
     * 权重
     */
    private Integer weight;
    
    /**
     * 该项得分
     */
    private Integer score;
    
    /**
     * 得分说明
     */
    private String scoreExplanation;
    
    /**
     * 数据源
     */
    private Integer dataSource;
    
    /**
     * 原始数据
     */
    private String rawData;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}

