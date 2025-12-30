package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.RiskScoreRule;
import com.flexiblepayroll.mapper.RiskScoreRuleMapper;
import com.flexiblepayroll.service.RiskScoreRuleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 评分规则Service实现类
 */
@Service
public class RiskScoreRuleServiceImpl extends ServiceImpl<RiskScoreRuleMapper, RiskScoreRule> implements RiskScoreRuleService {
    
    @Override
    public List<RiskScoreRule> getRulesByStandardId(Long standardId) {
        return baseMapper.selectByStandardId(standardId);
    }
    
    @Override
    public List<RiskScoreRule> getRulesByType(Integer ruleType) {
        return baseMapper.selectList(
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper.<RiskScoreRule>lambdaQuery()
            .eq(RiskScoreRule::getRuleType, ruleType)
            .eq(RiskScoreRule::getIsEnabled, 1)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchRules(List<RiskScoreRule> rules) {
        // 先删除原有的规则
        if (!rules.isEmpty()) {
            baseMapper.delete(
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper.<RiskScoreRule>lambdaQuery()
                .eq(RiskScoreRule::getStandardId, rules.get(0).getStandardId())
            );
        }
        
        // 保存新的规则
        return saveBatch(rules);
    }
}

