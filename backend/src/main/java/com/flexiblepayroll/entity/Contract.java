package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 合同实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("contract")
public class Contract implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 合同ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 合同类型：1-灵活用工确认单，2-正式合同
     */
    private Integer contractType;

    /**
     * 合同名称
     */
    private String contractName;

    /**
     * 合同内容
     */
    private String contractContent;

    /**
     * 合同文件URL
     */
    private String contractUrl;

    /**
     * 最终合同文件URL（后台上传的最终版本）
     */
    private String finalFileUrl;

    /**
     * 合同状态：0-生成中，1-待确认，2-已确认，3-已签署
     */
    private Integer status;

    /**
     * 生成时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 确认时间
     */
    private LocalDateTime confirmTime;

    /**
     * 签署时间
     */
    private LocalDateTime signTime;

    /**
     * 客户确认人
     */
    private String clientConfirmer;

    /**
     * 客户确认人电话
     */
    private String clientConfirmerPhone;

    /**
     * 后台确认人
     */
    private String adminConfirmer;
}
