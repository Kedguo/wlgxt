package com.flexiblepayroll.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 灵工Excel导入DTO类
 */
@Data
public class FreelancerExcelDTO {

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("身份证号")
    private String idCard;

    @ExcelProperty("性别")
    private String gender;

    @ExcelProperty("出生日期")
    private LocalDate birthday;

    @ExcelProperty("手机号")
    private String phone;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("地址")
    private String address;

    @ExcelProperty("银行名称及支行")
    private String bankName;

    @ExcelProperty("银行卡号")
    private String bankCard;

    @ExcelProperty("身份证正面URL")
    private String idCardFrontUrl;

    @ExcelProperty("身份证反面URL")
    private String idCardBackUrl;

    @ExcelProperty("状态")
    private String status;

    @ExcelProperty("结算金额")
    private BigDecimal settlementAmount;
}
