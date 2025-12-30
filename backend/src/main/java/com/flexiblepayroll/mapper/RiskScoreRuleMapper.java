package com.flexiblepayroll.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flexiblepayroll.entity.RiskScoreRule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 评分规则Mapper接口
 */
@Mapper
public interface RiskScoreRuleMapper extends BaseMapper<RiskScoreRule> {
    /**
     * 根据标准ID查询规则列表
     */
    List<RiskScoreRule> selectByStandardId(Long standardId);
}

