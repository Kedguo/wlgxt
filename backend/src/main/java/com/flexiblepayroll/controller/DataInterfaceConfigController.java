package com.flexiblepayroll.controller;

import com.flexiblepayroll.common.Result;
import com.flexiblepayroll.entity.DataInterfaceConfig;
import com.flexiblepayroll.service.DataInterfaceConfigService;
import com.flexiblepayroll.util.ApiKeyEncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据接口配置控制器
 */
@RestController
@RequestMapping("/admin/risk-control/interface")
public class DataInterfaceConfigController {
    
    @Autowired
    private DataInterfaceConfigService dataInterfaceConfigService;
    
    @Autowired
    private ApiKeyEncryptUtil apiKeyEncryptUtil;
    
    /**
     * 获取所有启用的数据接口
     * 注意：返回时会过滤掉API密钥信息
     */
    @GetMapping("/enabled")
    public Result<List<DataInterfaceConfig>> getEnabledInterfaces() {
        List<DataInterfaceConfig> interfaces = dataInterfaceConfigService.getEnabledInterfaces();
        // 过滤掉API密钥信息
        List<DataInterfaceConfig> safeInterfaces = filterSensitiveInfo(interfaces);
        return Result.success(safeInterfaces);
    }

    /**
     * 根据接口类型获取配置
     * 注意：返回时会过滤掉API密钥信息
     */
    @GetMapping("/by-type/{interfaceType}")
    public Result<DataInterfaceConfig> getConfigsByType(@PathVariable("interfaceType") Integer interfaceType) {
        DataInterfaceConfig config = dataInterfaceConfigService.getInterfaceConfig(interfaceType);
        // 过滤掉API密钥信息
        DataInterfaceConfig safeConfig = filterSensitiveInfo(config);
        return Result.success(safeConfig);
    }

    /**
     * 获取所有接口配置
     * 注意：返回时会过滤掉API密钥信息
     */
    @GetMapping("/list")
    public Result<List<DataInterfaceConfig>> getAllInterfaces() {
        List<DataInterfaceConfig> interfaces = dataInterfaceConfigService.list();
        // 过滤掉API密钥信息
        List<DataInterfaceConfig> safeInterfaces = filterSensitiveInfo(interfaces);
        return Result.success(safeInterfaces);
    }
    
    /**
     * 添加接口配置
     * 注意：API密钥会被加密存储
     */
    @PostMapping("/add")
    public Result<Boolean> addInterfaceConfig(@RequestBody DataInterfaceConfig config) {
        // 加密API密钥
        if (config.getApiKey() != null && !config.getApiKey().isEmpty()) {
            config.setApiKey(apiKeyEncryptUtil.encrypt(config.getApiKey()));
        }
        
        boolean result = dataInterfaceConfigService.save(config);
        return Result.success(result);
    }

    /**
     * 更新接口配置
     * 注意：API密钥会被加密存储，为空时保留原密钥
     */
    @PutMapping("/update")
    public Result<Boolean> updateInterfaceConfig(@RequestBody DataInterfaceConfig config) {
        // 处理API密钥更新
        if (config.getApiKey() != null) {
            if (config.getApiKey().isEmpty()) {
                // 如果传入空字符串，需要保留原密钥，先查询原配置
                DataInterfaceConfig original = dataInterfaceConfigService.getById(config.getId());
                if (original != null) {
                    config.setApiKey(original.getApiKey());
                }
            } else {
                // 非空字符串，加密存储
                config.setApiKey(apiKeyEncryptUtil.encrypt(config.getApiKey()));
            }
        } else {
            // 如果为null，保留原密钥，先查询原配置
            DataInterfaceConfig original = dataInterfaceConfigService.getById(config.getId());
            if (original != null) {
                config.setApiKey(original.getApiKey());
            }
        }
        
        boolean result = dataInterfaceConfigService.updateById(config);
        return Result.success(result);
    }

    /**
     * 删除接口配置
     */
    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteInterfaceConfig(@PathVariable("id") Long id) {
        boolean result = dataInterfaceConfigService.removeById(id);
        return Result.success(result);
    }

    /**
     * 测试接口连接
     */
    @PostMapping("/test/{configId}")
    public Result<Boolean> testInterfaceConnection(@PathVariable("configId") Long configId) {
        boolean result = dataInterfaceConfigService.testInterfaceConnection(configId);
        return Result.success(result);
    }
    
    /**
     * 过滤敏感信息（如API密钥）
     * @param config 原始配置
     * @return 过滤后的安全配置
     */
    private DataInterfaceConfig filterSensitiveInfo(DataInterfaceConfig config) {
        if (config == null) {
            return null;
        }
        
        // 创建副本避免修改原对象
        DataInterfaceConfig safeConfig = new DataInterfaceConfig();
        safeConfig.setId(config.getId());
        safeConfig.setInterfaceName(config.getInterfaceName());
        safeConfig.setInterfaceType(config.getInterfaceType());
        safeConfig.setInterfaceUrl(config.getInterfaceUrl());
        safeConfig.setRequestMethod(config.getRequestMethod());
        safeConfig.setRequestParams(config.getRequestParams());
        safeConfig.setResponseFormat(config.getResponseFormat());
        safeConfig.setIsEnabled(config.getIsEnabled());
        safeConfig.setCreator(config.getCreator());
        safeConfig.setCreateTime(config.getCreateTime());
        safeConfig.setUpdateTime(config.getUpdateTime());
        
        // API密钥不返回或只返回掩码
        if (config.getApiKey() != null && !config.getApiKey().isEmpty()) {
            safeConfig.setApiKey(apiKeyEncryptUtil.maskApiKey(config.getApiKey()));
        }
        
        return safeConfig;
    }
    
    /**
     * 批量过滤敏感信息
     * @param configs 原始配置列表
     * @return 过滤后的安全配置列表
     */
    private List<DataInterfaceConfig> filterSensitiveInfo(List<DataInterfaceConfig> configs) {
        return configs.stream()
                .map(this::filterSensitiveInfo)
                .collect(Collectors.toList());
    }
}
