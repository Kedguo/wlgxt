package com.flexiblepayroll.service;

import com.flexiblepayroll.entity.DataInterfaceConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 数据接口配置服务接口
 */
public interface DataInterfaceConfigService extends IService<DataInterfaceConfig> {
    
    /**
     * 获取所有启用的数据接口配置
     */
    List<DataInterfaceConfig> getEnabledInterfaces();
    
    /**
     * 根据接口类型获取接口配置
     */
    DataInterfaceConfig getInterfaceConfig(Integer interfaceType);
    
    /**
     * 测试接口连接
     */
    boolean testInterfaceConnection(Long configId);
    
    /**
     * 获取解密后的API密钥
     * 用于实际调用接口时获取明文密钥
     * @param interfaceType 接口类型
     * @return 解密后的API密钥，失败返回null
     */
    String getDecryptedApiKey(Integer interfaceType);
}