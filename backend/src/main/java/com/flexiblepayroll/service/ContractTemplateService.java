package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.ContractTemplate;

/**
 * 合同模板Service接口
 */
public interface ContractTemplateService extends IService<ContractTemplate> {
    
    /**
     * 获取默认模板
     */
    ContractTemplate getDefaultTemplate(Integer templateType);
    
    /**
     * 根据模板类型获取模板列表
     */
    java.util.List<ContractTemplate> getTemplatesByType(Integer templateType);
}
