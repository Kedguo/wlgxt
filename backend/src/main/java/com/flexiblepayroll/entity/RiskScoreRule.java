package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评分规则实体类
 * 用于存储风控评估的具体评分项目和规则
 */
@Data
@TableName("risk_score_rule")
public class RiskScoreRule {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 风控标准ID
     */
    private Long standardId;
    
    /**
     * 规则名称
     */
    private String ruleName;
    
    /**
     * 规则描述
     */
    private String description;
    
    /**
     * 规则类型：1-基本信息，2-工商信息，3-司法信息，4-舆情信息，5-财务信息，6-上下游关系
     */
    private Integer ruleType;
    
    /**
     * 权重（百分比）
     */
    private Integer weight;
    
    /**
     * 最高分
     */
    private Integer maxScore;
    
    /**
     * 规则条件表达式
     */
    private String conditionExpr;
    
    /**
     * 规则结果表达式
     */
    private String resultExpr;
    
    /**
     * 数据源：1-系统内，2-工商接口，3-企查查，4-舆情监测，5-司法接口
     */
    private Integer dataSource;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer isEnabled;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}