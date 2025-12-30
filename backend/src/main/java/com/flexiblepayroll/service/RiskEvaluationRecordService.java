package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.RiskEvaluationRecord;
import java.util.List;
import java.util.Map;

/**
 * 风控评估记录Service接口
 */

public interface RiskEvaluationRecordService extends IService<RiskEvaluationRecord> {
    /**
     * 创建风控评估任务
     */
    RiskEvaluationRecord createEvaluationTask(Long enterpriseId, Map<String, Object> enterpriseInfo);
    
    /**
     * 执行风控评估
     */
    RiskEvaluationRecord executeEvaluation(Long evaluationId, Map<String, Object> enterpriseInfo, Map<String, Object> externalData);
    
    /**
     * 获取企业的风控评估记录
     */
    List<RiskEvaluationRecord> getEnterpriseEvaluationRecords(Long enterpriseId);
    
    /**
     * 获取待人工审核的评估记录
     */
    List<RiskEvaluationRecord> getPendingReviewRecords();
    
    /**
     * 人工审核评估结果
     */
    RiskEvaluationRecord reviewEvaluation(Long evaluationId, int reviewResult, String reviewComments);
    
    /**
     * 根据ID获取评估记录
     */
    RiskEvaluationRecord getEvaluationById(Long evaluationId);
}

