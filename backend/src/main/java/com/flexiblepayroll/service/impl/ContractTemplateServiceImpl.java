package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.ContractTemplate;
import com.flexiblepayroll.mapper.ContractTemplateMapper;
import com.flexiblepayroll.service.ContractTemplateService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 合同模板Service实现类
 */
@Service
public class ContractTemplateServiceImpl extends ServiceImpl<ContractTemplateMapper, ContractTemplate> implements ContractTemplateService {

    @Override
    public ContractTemplate getDefaultTemplate(Integer templateType) {
        return baseMapper.selectOne(
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper.<ContractTemplate>lambdaQuery()
                .eq(ContractTemplate::getTemplateType, templateType)
                .eq(ContractTemplate::getIsDefault, 1)
        );
    }
    
    @Override
    public List<ContractTemplate> getTemplatesByType(Integer templateType) {
        return baseMapper.selectList(
                com.baomidou.mybatisplus.core.conditions.query.QueryWrapper.<ContractTemplate>lambdaQuery()
                .eq(ContractTemplate::getTemplateType, templateType)
                .orderByDesc(ContractTemplate::getUpdateTime)
        );
    }
}
