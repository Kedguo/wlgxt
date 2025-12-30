package com.flexiblepayroll.controller;

import com.flexiblepayroll.common.Result;
import com.flexiblepayroll.entity.RiskScoreRule;
import com.flexiblepayroll.service.RiskScoreRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 风控评分规则控制器
 */
@RestController
@RequestMapping("/admin/risk-control/rule")
public class RiskScoreRuleController {
    
    @Autowired
    private RiskScoreRuleService riskScoreRuleService;
    
    /**
     * 根据标准ID获取规则列表
     */
    @GetMapping("/by-standard/{standardId}")
    public Result<List<RiskScoreRule>> getRulesByStandardId(@PathVariable("standardId") Long standardId) {
        List<RiskScoreRule> rules = riskScoreRuleService.getRulesByStandardId(standardId);
        return Result.success(rules);
    }
    
    /**
     * 根据规则类型获取规则列表
     */
    @GetMapping("/by-type/{ruleType}")
    public Result<List<RiskScoreRule>> getRulesByType(@PathVariable("ruleType") String ruleType) {
        List<RiskScoreRule> rules = riskScoreRuleService.getRulesByType(ruleType);
        return Result.success(rules);
    }
    
    /**
     * 添加评分规则
     */
    @PostMapping("/add")
    public Result<Boolean> addRule(@RequestBody RiskScoreRule rule) {
        boolean result = riskScoreRuleService.save(rule);
        return Result.success(result);
    }
    
    /**
     * 更新评分规则
     */
    @PutMapping("/update")
    public Result<Boolean> updateRule(@RequestBody RiskScoreRule rule) {
        boolean result = riskScoreRuleService.updateById(rule);
        return Result.success(result);
    }
    
    /**
     * 删除评分规则
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteRule(@PathVariable("id") Long id) {
        boolean result = riskScoreRuleService.removeById(id);
        return Result.success(result);
    }
    
    /**
     * 批量保存评分规则
     */
    @PostMapping("/batch-save")
    public Result<Boolean> batchSaveRules(@RequestBody List<RiskScoreRule> rules) {
        boolean result = riskScoreRuleService.saveBatchRules(rules);
        return Result.success(result);
    }
}
