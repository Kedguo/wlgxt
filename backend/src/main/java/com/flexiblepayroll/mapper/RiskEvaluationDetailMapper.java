package com.flexiblepayroll.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flexiblepayroll.entity.RiskEvaluationDetail;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 风控评估详情Mapper接口
 */
@Mapper
public interface RiskEvaluationDetailMapper extends BaseMapper<RiskEvaluationDetail> {
    /**
     * 根据评估记录ID查询详情列表
     */
    List<RiskEvaluationDetail> selectByEvaluationId(Long evaluationId);
    
    /**
     * 批量插入评估详情
     */
    int insertBatch(List<RiskEvaluationDetail> detailList);
    
    /**
     * 根据评估记录ID删除详情
     */
    int deleteByEvaluationId(Long evaluationId);
}

