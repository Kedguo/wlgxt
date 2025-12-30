package com.flexiblepayroll.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flexiblepayroll.entity.Enterprise;
import com.flexiblepayroll.mapper.EnterpriseMapper;
import com.flexiblepayroll.service.EnterpriseService;
import com.flexiblepayroll.service.SmsService;
import com.flexiblepayroll.util.PasswordEncoderUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

/**
 * 企业信息Service实现类
 */
@Service
public class EnterpriseServiceImpl extends ServiceImpl<EnterpriseMapper, Enterprise> implements EnterpriseService {

    @Autowired
    private SmsService smsService;

    @Override
    public boolean approveEnterprise(Long enterpriseId) {
        Enterprise enterprise = this.getById(enterpriseId);
        if (enterprise == null) {
            return false;
        }

        // 更新企业状态为审核通过
        enterprise.setStatus(1); // 1-审核通过
        enterprise.setUpdateTime(LocalDateTime.now());

        // 生成登录账号和密码
        String loginAccount = generateLoginAccount(enterprise.getEnterpriseName());
        String rawPassword = generateRandomPassword();
        String encryptedPassword = PasswordEncoderUtil.encodePassword(rawPassword);
        
        // 设置登录信息 - 存储加密后的密码
        enterprise.setLoginAccount(loginAccount);
        enterprise.setLoginPassword(encryptedPassword); // 存储加密后的密码
        
        // 设置客户端登录链接
        String loginUrl = "https://www.example.com/enterprise/login";
        enterprise.setClientLoginUrl(loginUrl);
        
        // 默认AI招募匹配未授权
        enterprise.setAiRecruitmentAuthorized(0);

        // 保存更新
        boolean updated = this.updateById(enterprise);

        if (updated) {
            // 发送入驻成功短信 - 使用原始明文密码
            smsService.sendOnboardingSuccessSms(
                    enterprise.getContactPhone(),
                    enterprise.getEnterpriseName(),
                    loginAccount,
                    rawPassword, // 发送明文密码给企业用户
                    loginUrl
            );
        }

        return updated;
    }

    @Override
    public Integer getAiRecruitmentAuthorizationStatus(Long enterpriseId) {
        Enterprise enterprise = this.getById(enterpriseId);
        return enterprise != null ? enterprise.getAiRecruitmentAuthorized() : null;
    }

    @Override
    public boolean updateAiRecruitmentAuthorizationStatus(Long enterpriseId, Integer authorized) {
        Enterprise enterprise = this.getById(enterpriseId);
        if (enterprise == null) {
            return false;
        }

        enterprise.setAiRecruitmentAuthorized(authorized);
        enterprise.setUpdateTime(LocalDateTime.now());
        return this.updateById(enterprise);
    }

    @Override
    public String getRecruitmentMatchingSystemUrl(Long enterpriseId) {
        // 模拟获取招募匹配系统链接
        // 实际项目中这里可能会根据企业信息生成专属链接
        return "https://www.example.com/recruitment-matching?enterpriseId=" + enterpriseId;
    }

    /**
     * 生成企业登录账号
     */
    private String generateLoginAccount(String enterpriseName) {
        // 简化版：使用企业名称的拼音首字母+随机数字
        // 实际项目中应该使用更规范的生成规则
        String shortName = enterpriseName.replaceAll("[\u4e00-\u9fa5]", "").toLowerCase();
        if (shortName.isEmpty()) {
            shortName = "qy";
        }
        Random random = new Random();
        return shortName + "_" + (1000 + random.nextInt(9000));
    }

    /**
     * 生成随机登录密码
     */
    private String generateRandomPassword() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder(8);
        Random random = new Random();
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }
}