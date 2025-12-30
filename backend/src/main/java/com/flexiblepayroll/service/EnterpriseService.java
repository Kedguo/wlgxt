package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.Enterprise;

/**
 * 企业信息Service接口
 */
public interface EnterpriseService extends IService<Enterprise> {

    /**
     * 审核通过企业入驻申请
     * @param enterpriseId 企业ID
     * @return 是否审核成功
     */
    boolean approveEnterprise(Long enterpriseId);
    
    /**
     * 获取企业AI招募匹配授权状态
     * @param enterpriseId 企业ID
     * @return 授权状态：0-未授权，1-已授权
     */
    Integer getAiRecruitmentAuthorizationStatus(Long enterpriseId);
    
    /**
     * 更新企业AI招募匹配授权状态
     * @param enterpriseId 企业ID
     * @param authorized 授权状态：0-未授权，1-已授权
     * @return 是否更新成功
     */
    boolean updateAiRecruitmentAuthorizationStatus(Long enterpriseId, Integer authorized);
    
    /**
     * 获取AI招募匹配系统链接
     * @param enterpriseId 企业ID
     * @return 招募匹配系统链接
     */
    String getRecruitmentMatchingSystemUrl(Long enterpriseId);
}
