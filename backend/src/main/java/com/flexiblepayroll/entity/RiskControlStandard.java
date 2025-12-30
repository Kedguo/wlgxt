package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 风控标准实体类
 * 用于存储企业风控评估的标准配置
 */
@Data
@TableName("risk_control_standard")
public class RiskControlStandard {
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 标准名称
     */
    private String standardName;
    
    /**
     * 标准类型：1-行业标准，2-自定义标准
     */
    private Integer standardType;
    
    /**
     * 适用行业
     */
    private String applicableIndustry;
    
    /**
     * 标准描述
     */
    private String description;
    
    /**
     * 总分值
     */
    private Integer totalScore;
    
    /**
     * 合格分数线
     */
    private Integer passingScore;
    
    /**
     * 是否启用：0-禁用，1-启用
     */
    private Integer isEnabled;
    
    /**
     * 是否为默认标准：0-否，1-是
     */
    private Integer isDefault;
    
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
}