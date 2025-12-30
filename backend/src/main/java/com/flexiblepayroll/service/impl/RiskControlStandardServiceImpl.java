package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.RiskControlStandard;
import com.flexiblepayroll.mapper.RiskControlStandardMapper;
import com.flexiblepayroll.service.RiskControlStandardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * 风控标准Service实现类
 */
@Service
public class RiskControlStandardServiceImpl extends ServiceImpl<RiskControlStandardMapper, RiskControlStandard> implements RiskControlStandardService {
    
    @Override
    public RiskControlStandard getDefaultStandard() {
        return baseMapper.selectOne(
            new QueryWrapper<RiskControlStandard>().lambda()
            .eq(RiskControlStandard::getIsDefault, 1)
            .eq(RiskControlStandard::getIsEnabled, 1)
        );
    }
    
    @Override
    public List<RiskControlStandard> getStandardsByIndustry(String industry) {
        return baseMapper.selectList(
            new QueryWrapper<RiskControlStandard>().lambda()
            .like(RiskControlStandard::getApplicableIndustry, industry)
            .eq(RiskControlStandard::getIsEnabled, 1)
        );
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableStandard(Long standardId) {
        // 先将所有标准设为非默认
        baseMapper.update(
            new RiskControlStandard(),
            new UpdateWrapper<RiskControlStandard>().lambda()
            .set(RiskControlStandard::getIsDefault, 0)
        );
        
        // 再将指定标准设为默认并启用
        return update(
            new UpdateWrapper<RiskControlStandard>().lambda()
            .eq(RiskControlStandard::getId, standardId)
            .set(RiskControlStandard::getIsDefault, 1)
            .set(RiskControlStandard::getIsEnabled, 1)
        );
    }
}

