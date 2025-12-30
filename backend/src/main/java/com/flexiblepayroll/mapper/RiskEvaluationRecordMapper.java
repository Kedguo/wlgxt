package com.flexiblepayroll.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flexiblepayroll.entity.RiskEvaluationRecord;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 风控评估记录Mapper接口
 */
@Mapper
public interface RiskEvaluationRecordMapper extends BaseMapper<RiskEvaluationRecord> {
    /**
     * 根据企业ID查询评估记录列表
     */
    List<RiskEvaluationRecord> selectByEnterpriseId(Long enterpriseId);
    
    /**
     * 查询待人工审核的记录
     */
    List<RiskEvaluationRecord> selectPendingAuditRecords();
}

