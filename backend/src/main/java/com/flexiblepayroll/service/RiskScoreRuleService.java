package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.RiskScoreRule;
import java.util.List;

/**
 * 评分规则Service接口
 */
public interface RiskScoreRuleService extends IService<RiskScoreRule> {
    /**
     * 根据标准ID获取评分规则列表
     */
    List<RiskScoreRule> getRulesByStandardId(Long standardId);
    
    /**
     * 根据规则类型获取评分规则列表
     */
    List<RiskScoreRule> getRulesByType(Integer ruleType);
    
    /**
     * 批量保存评分规则
     */
    boolean saveBatchRules(List<RiskScoreRule> rules);
}

