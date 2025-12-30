package com.flexiblepayroll.service;

/**
 * 短信服务接口
 */
public interface SmsService {

    /**
     * 发送签约短信
     * @param phoneNumber 手机号码
     * @param contractName 合同名称
     * @return 是否发送成功
     */
    boolean sendSignSms(String phoneNumber, String contractName);
    
    /**
     * 发送企业入驻成功短信
     * @param phoneNumber 手机号码
     * @param enterpriseName 企业名称
     * @param loginAccount 登录账号
     * @param loginPassword 登录密码
     * @param loginUrl 登录链接
     * @return 是否发送成功
     */
    boolean sendOnboardingSuccessSms(String phoneNumber, String enterpriseName, String loginAccount, String loginPassword, String loginUrl);
}