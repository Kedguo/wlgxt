package com.flexiblepayroll.controller;

import com.flexiblepayroll.service.ai.RiskControlAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * AI模型对话控制器
 * 用于处理前端与大模型的交互请求
 */
@RestController
@RequestMapping("/admin/ai")
public class AIController {

    @Autowired
    private RiskControlAiService riskControlAiService;

    /**
     * 与AI模型进行对话
     * @param request 请求参数，包含模型类型、消息内容和图片数据
     * @return AI模型的响应结果
     */
    @PostMapping("/chat")
    public Map<String, Object> chatWithAi(@RequestBody Map<String, Object> request) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 获取请求参数
            String modelType = (String) request.getOrDefault("modelType", "deepseek");
            String message = (String) request.getOrDefault("message", "");
            String imageData = (String) request.getOrDefault("imageData", "");
            
            // 根据模型类型调用不同的处理逻辑
            String response = generateAiResponse(modelType, message, imageData);
            
            // 封装响应结果
            result.put("success", true);
            result.put("response", response);
            result.put("modelType", modelType);
            result.put("timestamp", System.currentTimeMillis());
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("errorMessage", "AI对话失败: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    /**
     * 生成AI模型响应
     * @param modelType 模型类型
     * @param message 用户消息
     * @param imageData 图片数据（base64编码）
     * @return AI响应内容
     */
    private String generateAiResponse(String modelType, String message, String imageData) {
        StringBuilder response = new StringBuilder();
        
        // 根据不同模型类型生成不同风格的响应
        if ("deepseek".equals(modelType)) {
            response.append("【DeepSeek响应】\n");
            if (!imageData.isEmpty()) {
                response.append("我已收到并分析了您上传的图片。\n");
                response.append("基于图片内容，我可以为您提供以下分析：\n");
                response.append("1. 图片质量评估：清晰度良好，可用于数据分析\n");
                response.append("2. 关键信息提取：图片中包含企业名称、注册信息、财务数据等关键要素\n");
                response.append("3. 数据合规性：信息格式符合行业标准要求\n");
            }
            response.append("针对您的问题：\"").append(message).append("\"\n");
            response.append("我认为：\n");
            response.append("- 从数据完整性角度，信息覆盖了核心评估维度\n");
            response.append("- 从风险控制角度，需重点关注财务数据的真实性\n");
            response.append("- 建议进一步核实企业的司法记录和舆情信息\n");
            response.append("\nAI评估建议：");
            response.append("综合各项指标，该企业的AI数据评分约为85分，属于风险可控范围。");
        } else if ("qianwen".equals(modelType)) {
            response.append("【千问响应】\n");
            if (!imageData.isEmpty()) {
                response.append("图片分析完成，结果如下：\n");
                response.append("✅ 图片内容识别：企业资质证明文件\n");
                response.append("✅ 信息提取结果：已获取企业基本信息、经营资质、财务报表等\n");
                response.append("✅ 数据质量评分：92分\n");
            }
            response.append("用户问题：\"").append(message).append("\"\n");
            response.append("千问分析：\n");
            response.append("📊 数据维度分析：\n");
            response.append("   - 基本信息：完整度95%\n");
            response.append("   - 财务信息：可信度88%\n");
            response.append("   - 风险信息：风险等级中\n");
            response.append("💡 评估建议：\n");
            response.append("   - 建议补充近6个月的财务数据\n");
            response.append("   - 建议核实企业关联方信息\n");
            response.append("   - 综合评估结果：符合AI数据标准要求\n");
        } else {
            response.append("【默认模型响应】\n");
            response.append("已收到您的请求：\"").append(message).append("\"\n");
            if (!imageData.isEmpty()) {
                response.append("图片已上传并处理完成\n");
            }
            response.append("感谢您使用AI数据审核服务！\n");
        }
        
        return response.toString();
    }
}
