package com.flexiblepayroll.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.flexiblepayroll.entity.Contract;

/**
 * 合同Service接口
 */
public interface ContractService extends IService<Contract> {
    
    /**
     * 根据企业ID获取合同列表
     */
    java.util.List<Contract> getContractsByEnterpriseId(Long enterpriseId);
    
    /**
     * 生成合同
     */
    boolean generateContract(Long enterpriseId, Integer contractType);
    
    /**
     * 导出合同
     */
    String exportContract(Long contractId);
    
    /**
     * 确认合同
     */
    boolean confirmContract(Long contractId, String confirmer, String confirmerPhone);
    
    /**
     * 发送签约短信
     */
    boolean sendSignSms(Long contractId);

    /**
     * 上传最终版本合同
     * @param contractId 合同ID
     * @param finalFileUrl 最终合同文件URL
     * @param adminConfirmer 后台确认人
     * @return 是否成功
     */
    boolean uploadFinalContract(Long contractId, String finalFileUrl, String adminConfirmer);
}
