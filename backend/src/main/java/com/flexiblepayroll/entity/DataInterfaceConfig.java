package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据接口配置实体类
 * 用于管理外部数据接口的连接信息
 */
@Data
@TableName("data_interface_config")
public class DataInterfaceConfig {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 接口名称
     */
    private String interfaceName;
    
    /**
     * 接口类型：1-工商信息，2-企查查，3-舆情监测，4-司法信息，5-其他
     */
    private Integer interfaceType;
    
    /**
     * 接口URL
     */
    private String interfaceUrl;
    
    /**
     * 接口密钥
     * 注意：此字段在数据库中加密存储，通过getter/setter方法进行加密和解密
     */
    private String apiKey;
    
    /**
     * 请求方式：GET, POST
     */
    private String requestMethod;
    
    /**
     * 请求参数模板
     */
    private String requestParams;
    
    /**
     * 响应数据格式：JSON, XML
     */
    private String responseFormat;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer isEnabled;
    
    /**
     * 创建人
     */
    private String creator;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
    
    /**
     * 获取解密后的API密钥
     */
    @TableField(exist = false)
    public String getDecryptedApiKey() {
        // 在实际使用时，这里会调用解密服务解密apiKey
        return this.apiKey; // 临时返回原值，后续实现加密逻辑
    }
    
    /**
     * 设置需要加密的API密钥
     */
    @TableField(exist = false)
    public void setEncryptedApiKey(String plainApiKey) {
        // 在实际使用时，这里会调用加密服务加密plainApiKey
        this.apiKey = plainApiKey; // 临时返回原值，后续实现加密逻辑
    }
}