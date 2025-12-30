package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.RiskControlStandard;
import java.util.List;

/**
 * 风控标准Service接口
 */
public interface RiskControlStandardService extends IService<RiskControlStandard> {
    /**
     * 获取默认风控标准
     */
    RiskControlStandard getDefaultStandard();
    
    /**
     * 根据行业获取适用标准
     */
    List<RiskControlStandard> getStandardsByIndustry(String industry);
    
    /**
     * 启用标准（同时禁用其他默认标准）
     */
    boolean enableStandard(Long standardId);
}

