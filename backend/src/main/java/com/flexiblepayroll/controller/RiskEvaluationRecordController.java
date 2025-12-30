package com.flexiblepayroll.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.flexiblepayroll.common.Result;
import com.flexiblepayroll.entity.RiskEvaluationRecord;
import com.flexiblepayroll.service.RiskEvaluationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 风控评估记录Controller
 */
@RestController
@RequestMapping("/api/risk-evaluation-record")
public class RiskEvaluationRecordController {

    @Autowired
    private RiskEvaluationRecordService riskEvaluationRecordService;

    @PostMapping("/create")
    public Result<RiskEvaluationRecord> createEvaluationTask(@RequestParam Long enterpriseId, @RequestParam Long standardId) {
        return Result.success(riskEvaluationRecordService.createEvaluationTask(enterpriseId, standardId));
    }

    @PostMapping("/execute/{id}")
    public Result<Boolean> executeEvaluation(@PathVariable Long id) {
        return Result.success(riskEvaluationRecordService.executeEvaluation(id));
    }

    @GetMapping("/enterprise/{enterpriseId}")
    public Result<List<RiskEvaluationRecord>> getEnterpriseEvaluationRecords(@PathVariable Long enterpriseId) {
        return Result.success(riskEvaluationRecordService.getEnterpriseEvaluationRecords(enterpriseId));
    }

    @GetMapping("/pending-review")
    public Result<List<RiskEvaluationRecord>> getPendingReviewRecords() {
        return Result.success(riskEvaluationRecordService.getPendingReviewRecords());
    }

    @PostMapping("/review/{id}")
    public Result<RiskEvaluationRecord> reviewEvaluation(@PathVariable Long id, @RequestParam int result, @RequestParam String comments) {
        return Result.success(riskEvaluationRecordService.reviewEvaluation(id, result, comments));
    }

    @GetMapping("/{id}")
    public Result<RiskEvaluationRecord> getEvaluationById(@PathVariable Long id) {
        return Result.success(riskEvaluationRecordService.getEvaluationById(id));
    }
}
