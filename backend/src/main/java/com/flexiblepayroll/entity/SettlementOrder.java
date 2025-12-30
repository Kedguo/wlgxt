package com.flexiblepayroll.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 结算单实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("settlement_order")
public class SettlementOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 结算单ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 企业ID
     */
    private Long enterpriseId;

    /**
     * 任务ID
     */
    private Long taskId;

    /**
     * 灵工ID
     */
    private Long freelancerId;

    /**
     * 结算周期
     */
    private String settlementPeriod;

    /**
     * 工作天数
     */
    private Integer workDays;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 个税金额
     */
    private BigDecimal taxAmount;

    /**
     * 实际支付金额
     */
    private BigDecimal actualPayAmount;

    /**
     * 状态：1-待结算，2-已结算，3-已支付
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}