package com.flexiblepayroll.service.impl;

import com.flexiblepayroll.service.SmsService;
import org.springframework.stereotype.Service;

/**
 * 短信服务实现类
 */
@Service
public class SmsServiceImpl implements SmsService {

    @Override
    public boolean sendSignSms(String phoneNumber, String contractName) {
        try {
            // 模拟调用第三方短信服务发送签约短信
            System.out.println("向" + phoneNumber + "发送签约短信：");
            System.out.println("您好！您的合同《" + contractName + "》已准备就绪，请登录系统查看并签署。");
            
            // 实际项目中这里会调用真实的短信API，例如阿里云短信服务、腾讯云短信服务等
            // 示例代码（阿里云短信服务）：
            /*
            DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou", "accessKeyId", "accessKeySecret");
            IAcsClient client = new DefaultAcsClient(profile);
            SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(phoneNumber);
            request.setSignName("微灵工");
            request.setTemplateCode("SMS_123456789");
            request.setTemplateParam("{\"contractName\":\"" + contractName + "\"}");
            SendSmsResponse response = client.getAcsResponse(request);
            return "OK".equals(response.getCode());
            */
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean sendOnboardingSuccessSms(String phoneNumber, String enterpriseName, String loginAccount, String loginPassword, String loginUrl) {
        try {
            // 模拟调用第三方短信服务发送入驻成功短信
            System.out.println("向" + phoneNumber + "发送企业入驻成功短信：");
            System.out.println("【微灵工】");
            System.out.println("恭喜您，" + enterpriseName + "入驻成功！");
            System.out.println("登录账号：" + loginAccount);
            System.out.println("登录密码：" + loginPassword);
            System.out.println("登录链接：" + loginUrl);
            System.out.println("请及时登录系统并修改初始密码。");
            
            // 实际项目中这里会调用真实的短信API
            // 示例代码（阿里云短信服务）：
            /*
            DefaultProfile profile = DefaultProfile.getProfile("cn-hangzhou", "accessKeyId", "accessKeySecret");
            IAcsClient client = new DefaultAcsClient(profile);
            SendSmsRequest request = new SendSmsRequest();
            request.setPhoneNumbers(phoneNumber);
            request.setSignName("微灵工");
            request.setTemplateCode("SMS_987654321");
            request.setTemplateParam(String.format("{\"enterpriseName\":\"%s\",\"loginAccount\":\"%s\",\"loginPassword\":\"%s\",\"loginUrl\":\"%s\"}", 
                enterpriseName, loginAccount, loginPassword, loginUrl));
            SendSmsResponse response = client.getAcsResponse(request);
            return "OK".equals(response.getCode());
            */
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}