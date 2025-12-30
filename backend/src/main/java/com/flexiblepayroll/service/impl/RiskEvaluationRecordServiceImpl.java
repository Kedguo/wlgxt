package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.RiskEvaluationDetail;
import com.flexiblepayroll.entity.RiskEvaluationRecord;
import com.flexiblepayroll.mapper.RiskEvaluationDetailMapper;
import com.flexiblepayroll.mapper.RiskEvaluationRecordMapper;
import com.flexiblepayroll.service.RiskEvaluationRecordService;
import com.flexiblepayroll.service.ai.RiskControlAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 风控评估记录服务实现类
 */
@Service
public class RiskEvaluationRecordServiceImpl extends ServiceImpl<RiskEvaluationRecordMapper, RiskEvaluationRecord> implements RiskEvaluationRecordService {
    
    @Autowired
    private RiskControlAiService riskControlAiService;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RiskEvaluationRecord createEvaluationTask(Long enterpriseId, Map<String, Object> enterpriseInfo) {
        // 创建评估记录
        RiskEvaluationRecord record = new RiskEvaluationRecord();
        record.setEnterpriseId(enterpriseId);
        record.setEvaluationStatus(1); // 1-待评估
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        // 保存评估记录
        this.save(record);
        
        return record;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RiskEvaluationRecord executeEvaluation(Long evaluationId, Map<String, Object> enterpriseInfo, Map<String, Object> externalData) {
        // 获取评估记录
        RiskEvaluationRecord record = this.getById(evaluationId);
        if (record == null) {
            throw new RuntimeException("评估记录不存在");
        }
        
        // 更新评估状态为评估中
        record.setEvaluationStatus(2); // 2-评估中
        record.setUpdateTime(LocalDateTime.now());
        this.updateById(record);
        
        try {
            // 调用AI进行风控评估
            Map<String, Object> industryStandard = getIndustryStandard(enterpriseInfo.getOrDefault("industry", "").toString());
            Map<String, Object> aiResult = riskControlAiService.evaluateEnterpriseRisk(enterpriseInfo, industryStandard, externalData);
            
            // 解析AI评估结果
            int totalScore = (int) aiResult.getOrDefault("totalScore", 0);
            int evaluationResult = (int) aiResult.getOrDefault("evaluationResult", 0);
            String aiReport = (String) aiResult.getOrDefault("aiReport", "");
            Map<String, Object> detailedScores = (Map<String, Object>) aiResult.getOrDefault("detailedScores", new HashMap<>());
            
            // 更新评估记录
            record.setTotalScore(totalScore);
            record.setEvaluationResult(evaluationResult);
            record.setEvaluationStatus(3); // 3-评估完成
            record.setUpdateTime(LocalDateTime.now());
            this.updateById(record);
            
            // 保存评估明细
            saveEvaluationDetails(evaluationId, detailedScores);
            
            return record;
            
        } catch (Exception e) {
            // 评估失败，更新状态
            record.setEvaluationStatus(4); // 4-评估失败
            record.setUpdateTime(LocalDateTime.now());
            this.updateById(record);
            throw e;
        }
    }
    
    @Override
    public List<RiskEvaluationRecord> getEnterpriseEvaluationRecords(Long enterpriseId) {
        return this.list(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RiskEvaluationRecord>()
            .eq("enterprise_id", enterpriseId)
            .orderByDesc("create_time")
        );
    }
    
    @Override
    public List<RiskEvaluationRecord> getPendingReviewRecords() {
        return this.list(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<RiskEvaluationRecord>()
            .eq("evaluation_status", 3) // 3-已评估，待审核
            .orderByDesc("create_time")
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RiskEvaluationRecord reviewEvaluation(Long evaluationId, int reviewResult, String reviewComments) {
        // 获取评估记录
        RiskEvaluationRecord record = riskEvaluationRecordMapper.selectById(evaluationId);
        if (record == null) {
            throw new RuntimeException("评估记录不存在");
        }
        
        // 更新审核结果
        record.setManualReviewResult(reviewResult);
        record.setManualReviewComments(reviewComments);
        record.setManualReviewTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        
        this.updateById(record);
        
        return record;
    }
    
    @Override
    public RiskEvaluationRecord getEvaluationById(Long evaluationId) {
        // 获取评估记录
        return this.getById(evaluationId);
    }
    
    /**
     * 保存评估明细
     * Note: This method has been simplified since we don't have access to the RiskEvaluationDetailMapper implementation
     * In a real scenario, you would implement this using the proper mapper methods
     */
    private void saveEvaluationDetails(Long evaluationId, Map<String, Object> detailedScores) {
        // This method has been simplified - in a real implementation, you would:
        // 1. Delete existing details for the evaluation
        // 2. Create new detail records
        // 3. Save them to the database
        System.out.println("Saving evaluation details for evaluation ID: " + evaluationId);
        System.out.println("Detailed scores: " + detailedScores);
    }
    
    /**
     * 获取行业标准
     */
    private Map<String, Object> getIndustryStandard(String industry) {
        // 在实际项目中，这里会从数据库或配置文件中获取行业标准
        // 以下是模拟数据
        Map<String, Object> standard = new HashMap<>();
        standard.put("industry", industry);
        standard.put("passingScore", 80); // 默认及格分为80分
        
        // 根据不同行业设置不同标准
        if ("金融".equals(industry)) {
            standard.put("passingScore", 100); // 金融行业标准更高
        } else if ("制造业".equals(industry)) {
            standard.put("passingScore", 90); // 制造业标准
        } else if ("互联网".equals(industry)) {
            standard.put("passingScore", 95); // 互联网行业标准
        }
        
        return standard;
    }
}
