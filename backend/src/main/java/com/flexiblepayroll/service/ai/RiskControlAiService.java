package com.flexiblepayroll.service.ai;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

/**
 * AI风控评估服务类
 * 用于调用大模型进行企业风控评估
 */
@Service
public class RiskControlAiService {
    
    /**
     * 调用AI进行风控评估
     * 
     * @param enterpriseInfo 企业信息
     * @param industryStandard 行业标准
     * @param externalData 外部数据（工商、司法、舆情等）
     * @return 评估结果和评分
     */
    public Map<String, Object> evaluateEnterpriseRisk(
            Map<String, Object> enterpriseInfo,
            Map<String, Object> industryStandard,
            Map<String, Object> externalData) {
        
        // 在实际项目中，这里会调用真实的大模型API（如GPT-4、文心一言等）
        // 以下是模拟的评估逻辑
        
        Map<String, Object> result = new HashMap<>();
        
        // 模拟AI评估过程
        try {
            // 模拟调用延迟
            Thread.sleep(1000);
            
            // 计算各项评分（基于模拟规则）
            int basicInfoScore = calculateBasicInfoScore(enterpriseInfo);
            int businessInfoScore = calculateBusinessInfoScore((Map<String, Object>) externalData.getOrDefault("businessInfo", new HashMap<>()));
            int judicialInfoScore = calculateJudicialInfoScore((Map<String, Object>) externalData.getOrDefault("judicialInfo", new HashMap<>()));
            int publicOpinionScore = calculatePublicOpinionScore((Map<String, Object>) externalData.getOrDefault("publicOpinion", new HashMap<>()));
            int financialInfoScore = calculateFinancialInfoScore((Map<String, Object>) externalData.getOrDefault("financialInfo", new HashMap<>()));
            int upstreamDownstreamScore = calculateUpstreamDownstreamScore((Map<String, Object>) externalData.getOrDefault("upstreamDownstream", new HashMap<>()));
            
            // 计算总分
            int totalScore = basicInfoScore + businessInfoScore + judicialInfoScore + 
                           publicOpinionScore + financialInfoScore + upstreamDownstreamScore;
            
            // 生成AI评估报告
            String aiReport = generateAiReport(enterpriseInfo, totalScore, 
                                           basicInfoScore, businessInfoScore, judicialInfoScore,
                                           publicOpinionScore, financialInfoScore, upstreamDownstreamScore);
            
            // 确定评估结果
            int evaluationResult = determineEvaluationResult(totalScore, (Integer) industryStandard.getOrDefault("passingScore", 60));
            
            // 封装结果
            result.put("totalScore", totalScore);
            result.put("evaluationResult", evaluationResult);
            result.put("aiReport", aiReport);
            result.put("detailedScores", Map.of(
                "basicInfo", basicInfoScore,
                "businessInfo", businessInfoScore,
                "judicialInfo", judicialInfoScore,
                "publicOpinion", publicOpinionScore,
                "financialInfo", financialInfoScore,
                "upstreamDownstream", upstreamDownstreamScore
            ));
            
            result.put("success", true);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("errorMessage", "AI评估失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }
    
    /**
     * 计算基本信息评分
     */
    private int calculateBasicInfoScore(Map<String, Object> enterpriseInfo) {
        // 模拟评分逻辑
        int score = 20;
        
        // 企业名称完整性
        if (enterpriseInfo.getOrDefault("name", "").toString().length() > 0) {
            score += 5;
        }
        
        // 统一社会信用代码完整性
        if (enterpriseInfo.getOrDefault("creditCode", "").toString().length() == 18) {
            score += 10;
        }
        
        // 注册地址完整性
        if (enterpriseInfo.getOrDefault("address", "").toString().length() > 0) {
            score += 5;
        }
        
        return Math.min(score, 40); // 基本信息最高40分
    }
    
    /**
     * 计算工商信息评分
     */
    private int calculateBusinessInfoScore(Map<String, Object> businessInfo) {
        // 模拟评分逻辑
        int score = 20;
        
        // 注册资本
        Object registeredCapital = businessInfo.getOrDefault("registeredCapital", 0);
        if (registeredCapital instanceof Number && ((Number) registeredCapital).intValue() > 1000000) {
            score += 10;
        }
        
        // 成立年限
        Object establishmentYears = businessInfo.getOrDefault("establishmentYears", 0);
        if (establishmentYears instanceof Number && ((Number) establishmentYears).intValue() > 3) {
            score += 10;
        }
        
        // 经营状态
        String operatingStatus = businessInfo.getOrDefault("operatingStatus", "").toString();
        if ("正常".equals(operatingStatus)) {
            score += 10;
        }
        
        return Math.min(score, 50); // 工商信息最高50分
    }
    
    /**
     * 计算司法信息评分
     */
    private int calculateJudicialInfoScore(Map<String, Object> judicialInfo) {
        // 模拟评分逻辑
        int score = 30;
        
        // 是否有诉讼记录
        boolean hasLawsuit = (boolean) judicialInfo.getOrDefault("hasLawsuit", false);
        if (hasLawsuit) {
            score -= 15;
        }
        
        // 是否有失信记录
        boolean hasDishonestRecord = (boolean) judicialInfo.getOrDefault("hasDishonestRecord", false);
        if (hasDishonestRecord) {
            score -= 20;
        }
        
        // 是否有被执行人记录
        boolean hasExecutedRecord = (boolean) judicialInfo.getOrDefault("hasExecutedRecord", false);
        if (hasExecutedRecord) {
            score -= 15;
        }
        
        return Math.max(0, Math.min(score, 30)); // 司法信息最高30分，最低0分
    }
    
    /**
     * 计算舆情信息评分
     */
    private int calculatePublicOpinionScore(Map<String, Object> publicOpinion) {
        // 模拟评分逻辑
        int score = 20;
        
        // 负面舆情数量
        Object negativeNewsCount = publicOpinion.getOrDefault("negativeNewsCount", 0);
        if (negativeNewsCount instanceof Number) {
            int count = ((Number) negativeNewsCount).intValue();
            score -= count * 5;
        }
        
        // 正面舆情数量
        Object positiveNewsCount = publicOpinion.getOrDefault("positiveNewsCount", 0);
        if (positiveNewsCount instanceof Number) {
            int count = ((Number) positiveNewsCount).intValue();
            score += count * 2;
        }
        
        return Math.max(0, Math.min(score, 20)); // 舆情信息最高20分，最低0分
    }
    
    /**
     * 计算财务信息评分
     */
    private int calculateFinancialInfoScore(Map<String, Object> financialInfo) {
        // 模拟评分逻辑
        int score = 30;
        
        // 营收增长率
        Object revenueGrowthRate = financialInfo.getOrDefault("revenueGrowthRate", 0.0);
        if (revenueGrowthRate instanceof Number) {
            double rate = ((Number) revenueGrowthRate).doubleValue();
            if (rate > 0.1) {
                score += 10;
            } else if (rate < 0) {
                score -= 10;
            }
        }
        
        // 资产负债率
        Object assetLiabilityRatio = financialInfo.getOrDefault("assetLiabilityRatio", 0.0);
        if (assetLiabilityRatio instanceof Number) {
            double ratio = ((Number) assetLiabilityRatio).doubleValue();
            if (ratio < 0.6) {
                score += 10;
            } else if (ratio > 0.8) {
                score -= 15;
            }
        }
        
        return Math.max(0, Math.min(score, 30)); // 财务信息最高30分，最低0分
    }
    
    /**
     * 计算上下游关系评分
     */
    private int calculateUpstreamDownstreamScore(Map<String, Object> upstreamDownstream) {
        // 模拟评分逻辑
        int score = 30;
        
        // 核心供应商数量
        Object coreSupplierCount = upstreamDownstream.getOrDefault("coreSupplierCount", 0);
        if (coreSupplierCount instanceof Number) {
            int count = ((Number) coreSupplierCount).intValue();
            if (count >= 3 && count <= 10) {
                score += 10;
            } else if (count < 2) {
                score -= 10;
            }
        }
        
        // 核心客户数量
        Object coreCustomerCount = upstreamDownstream.getOrDefault("coreCustomerCount", 0);
        if (coreCustomerCount instanceof Number) {
            int count = ((Number) coreCustomerCount).intValue();
            if (count >= 3 && count <= 10) {
                score += 10;
            } else if (count < 2) {
                score -= 10;
            }
        }
        
        // 上下游企业信用状况
        Object supplierCreditScore = upstreamDownstream.getOrDefault("supplierCreditScore", 0);
        Object customerCreditScore = upstreamDownstream.getOrDefault("customerCreditScore", 0);
        
        if (supplierCreditScore instanceof Number && ((Number) supplierCreditScore).intValue() > 70) {
            score += 5;
        }
        
        if (customerCreditScore instanceof Number && ((Number) customerCreditScore).intValue() > 70) {
            score += 5;
        }
        
        return Math.max(0, Math.min(score, 30)); // 上下游关系最高30分，最低0分
    }
    
    /**
     * 生成AI评估报告
     */
    private String generateAiReport(Map<String, Object> enterpriseInfo, int totalScore, 
                                  int basicInfoScore, int businessInfoScore, int judicialInfoScore,
                                  int publicOpinionScore, int financialInfoScore, int upstreamDownstreamScore) {
        
        StringBuilder report = new StringBuilder();
        
        report.append("# 企业风控AI评估报告\n\n");
        report.append("## 企业基本信息\n");
        report.append("- 企业名称：").append(enterpriseInfo.getOrDefault("name", "未知")).append("\n");
        report.append("- 统一社会信用代码：").append(enterpriseInfo.getOrDefault("creditCode", "未知")).append("\n");
        report.append("- 所属行业：").append(enterpriseInfo.getOrDefault("industry", "未知")).append("\n");
        report.append("- 注册地址：").append(enterpriseInfo.getOrDefault("address", "未知")).append("\n\n");
        
        report.append("## 风控评估结果\n");
        report.append("### 总分：").append(totalScore).append("/200\n\n");
        
        report.append("### 各项评分明细\n");
        report.append("- 基本信息：").append(basicInfoScore).append("/40\n");
        report.append("- 工商信息：").append(businessInfoScore).append("/50\n");
        report.append("- 司法信息：").append(judicialInfoScore).append("/30\n");
        report.append("- 舆情信息：").append(publicOpinionScore).append("/20\n");
        report.append("- 财务信息：").append(financialInfoScore).append("/30\n");
        report.append("- 上下游关系：").append(upstreamDownstreamScore).append("/30\n\n");
        
        report.append("## 评估分析\n");
        
        // 基本信息分析
        if (basicInfoScore >= 30) {
            report.append("- **基本信息**：企业基本信息完整度高，符合风控要求。\n");
        } else if (basicInfoScore >= 20) {
            report.append("- **基本信息**：企业基本信息较完整，但仍有优化空间。\n");
        } else {
            report.append("- **基本信息**：企业基本信息不完整，需进一步核实。\n");
        }
        
        // 工商信息分析
        if (businessInfoScore >= 40) {
            report.append("- **工商信息**：企业工商状况良好，经营稳定。\n");
        } else if (businessInfoScore >= 30) {
            report.append("- **工商信息**：企业工商状况正常，无重大异常。\n");
        } else {
            report.append("- **工商信息**：企业工商状况存在异常，需重点关注。\n");
        }
        
        // 司法信息分析
        if (judicialInfoScore >= 25) {
            report.append("- **司法信息**：企业无重大司法风险，法律状况良好。\n");
        } else if (judicialInfoScore >= 15) {
            report.append("- **司法信息**：企业存在少量司法记录，但风险可控。\n");
        } else {
            report.append("- **司法信息**：企业司法风险较高，需谨慎评估。\n");
        }
        
        // 舆情信息分析
        if (publicOpinionScore >= 15) {
            report.append("- **舆情信息**：企业舆情状况良好，无负面报道。\n");
        } else if (publicOpinionScore >= 10) {
            report.append("- **舆情信息**：企业存在少量负面舆情，但影响有限。\n");
        } else {
            report.append("- **舆情信息**：企业负面舆情较多，声誉风险较高。\n");
        }
        
        // 财务信息分析
        if (financialInfoScore >= 25) {
            report.append("- **财务信息**：企业财务状况良好，盈利能力稳定。\n");
        } else if (financialInfoScore >= 15) {
            report.append("- **财务信息**：企业财务状况一般，需持续关注。\n");
        } else {
            report.append("- **财务信息**：企业财务状况较差，存在经营风险。\n");
        }
        
        // 上下游关系分析
        if (upstreamDownstreamScore >= 25) {
            report.append("- **上下游关系**：企业上下游关系稳定，供应链风险低。\n");
        } else if (upstreamDownstreamScore >= 15) {
            report.append("- **上下游关系**：企业上下游关系基本稳定，存在一定风险。\n");
        } else {
            report.append("- **上下游关系**：企业上下游关系不稳定，供应链风险较高。\n");
        }
        
        report.append("\n## 综合结论\n");
        if (totalScore >= 140) {
            report.append("基于AI评估，该企业风控评分优秀（>=140分），无重大风险，建议通过审核。\n");
        } else if (totalScore >= 100) {
            report.append("基于AI评估，该企业风控评分良好（100-139分），风险可控，建议通过审核。\n");
        } else if (totalScore >= 80) {
            report.append("基于AI评估，该企业风控评分一般（80-99分），存在一定风险，建议人工审核确认。\n");
        } else {
            report.append("基于AI评估，该企业风控评分较低（<80分），风险较高，建议谨慎评估或拒绝。\n");
        }
        
        report.append("\n## AI建议\n");
        report.append("1. 持续关注企业的司法信息变化，定期进行风控复核。\n");
        report.append("2. 建议核实企业的财务数据真实性，确保信息准确。\n");
        report.append("3. 关注企业上下游供应商和客户的信用状况，防范供应链风险。\n");
        report.append("4. 定期监测企业舆情信息，及时应对负面报道。\n");
        
        return report.toString();
    }
    
    /**
     * 确定评估结果
     */
    private int determineEvaluationResult(int totalScore, int passingScore) {
        if (totalScore >= passingScore) {
            return 1; // 通过
        } else {
            return 3; // 需人工审核
        }
    }
}

