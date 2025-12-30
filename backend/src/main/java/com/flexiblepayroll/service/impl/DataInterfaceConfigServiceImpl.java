package com.flexiblepayroll.service.impl;

import com.flexiblepayroll.entity.DataInterfaceConfig;
import com.flexiblepayroll.mapper.DataInterfaceConfigMapper;
import com.flexiblepayroll.service.DataInterfaceConfigService;
import com.flexiblepayroll.util.ApiKeyEncryptUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import okhttp3.*;

/**
 * 数据接口配置服务实现类
 */
@Service
public class DataInterfaceConfigServiceImpl extends ServiceImpl<DataInterfaceConfigMapper, DataInterfaceConfig> implements DataInterfaceConfigService {
    
    private static final Logger logger = Logger.getLogger(DataInterfaceConfigServiceImpl.class.getName());
    
    @Autowired
    private ApiKeyEncryptUtil apiKeyEncryptUtil;
    
    /**
     * 获取所有启用的数据接口配置
     */
    @Override
    public List<DataInterfaceConfig> getEnabledInterfaces() {
        Map<String, Object> params = new HashMap<>();
        params.put("is_enabled", true);
        return listByMap(params);
    }
    
    /**
     * 根据接口类型获取接口配置
     */
    @Override
    public DataInterfaceConfig getInterfaceConfig(Integer interfaceType) {
        Map<String, Object> params = new HashMap<>();
        params.put("interface_type", interfaceType);
        params.put("is_enabled", true);
        List<DataInterfaceConfig> configs = listByMap(params);
        return configs.isEmpty() ? null : configs.get(0);
    }
    
    /**
     * 测试接口连接
     */
    @Override
    public boolean testInterfaceConnection(Long configId) {
        try {
            // 获取接口配置
            DataInterfaceConfig config = getById(configId);
            if (config == null || !config.getIsEnabled()) {
                logger.warning("接口配置不存在或未启用: " + configId);
                return false;
            }
            
            // 解密API密钥用于测试连接
            String decryptedApiKey = null;
            if (config.getApiKey() != null && !config.getApiKey().isEmpty()) {
                try {
                    decryptedApiKey = apiKeyEncryptUtil.decrypt(config.getApiKey());
                    logger.info("成功解密API密钥，开始测试连接");
                } catch (Exception e) {
                    logger.severe("解密API密钥失败: " + e.getMessage());
                    return false;
                }
            }
            
            // 构建请求
            OkHttpClient client = new OkHttpClient().newBuilder().build();
            Request.Builder requestBuilder = new Request.Builder()
                    .url(config.getInterfaceUrl());
            
            // 添加API密钥到请求头
            if (decryptedApiKey != null && !decryptedApiKey.isEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer " + decryptedApiKey);
                requestBuilder.addHeader("Api-Key", decryptedApiKey);
            }
            
            // 构建请求体（如果有）
            if ("POST".equalsIgnoreCase(config.getRequestMethod()) && config.getRequestParams() != null) {
                MediaType mediaType = MediaType.parse("application/json");
                RequestBody body = RequestBody.create(config.getRequestParams(), mediaType);
                requestBuilder.post(body);
            } else {
                requestBuilder.get();
            }
            
            // 发送请求
            Request request = requestBuilder.build();
            Response response = client.newCall(request).execute();
            
            // 检查响应状态
            boolean isSuccessful = response.isSuccessful();
            logger.info("接口连接测试结果: " + isSuccessful + ", 状态码: " + response.code());
            
            return isSuccessful;
            
        } catch (IOException e) {
            logger.severe("测试接口连接异常: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("测试接口连接发生未知错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 获取解密后的API密钥
     * 用于实际调用接口时获取明文密钥
     */
    @Override
    public String getDecryptedApiKey(Integer interfaceType) {
        DataInterfaceConfig config = getInterfaceConfig(interfaceType);
        if (config != null && config.getApiKey() != null && !config.getApiKey().isEmpty()) {
            try {
                return apiKeyEncryptUtil.decrypt(config.getApiKey());
            } catch (Exception e) {
                logger.severe("解密API密钥失败: " + e.getMessage());
                return null;
            }
        }
        return null;
    }
}
