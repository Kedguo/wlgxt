package com.flexiblepayroll.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * API密钥加密工具类
 * 用于安全地加密和解密API密钥信息
 */
@Component
public class ApiKeyEncryptUtil {
    
    // 加密密钥，应从配置文件或环境变量读取
    @Value("${api.encrypt.key:default_secure_key_2024}")
    private String secretKey;
    
    // 加密算法
    private static final String ALGORITHM = "AES";
    
    /**
     * 加密API密钥
     * @param plainText 原始API密钥
     * @return 加密后的API密钥（Base64编码）
     */
    public String encrypt(String plainText) {
        try {
            // 确保密钥长度为16字节（AES-128）
            byte[] keyBytes = new byte[16];
            byte[] secretKeyBytes = secretKey.getBytes("UTF-8");
            System.arraycopy(secretKeyBytes, 0, keyBytes, 0, Math.min(secretKeyBytes.length, keyBytes.length));
            
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);
            
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("加密API密钥失败", e);
        }
    }
    
    /**
     * 解密API密钥
     * @param encryptedText 加密后的API密钥（Base64编码）
     * @return 解密后的原始API密钥
     */
    public String decrypt(String encryptedText) {
        try {
            if (encryptedText == null || encryptedText.isEmpty()) {
                return null;
            }
            
            // 确保密钥长度为16字节（AES-128）
            byte[] keyBytes = new byte[16];
            byte[] secretKeyBytes = secretKey.getBytes("UTF-8");
            System.arraycopy(secretKeyBytes, 0, keyBytes, 0, Math.min(secretKeyBytes.length, keyBytes.length));
            
            SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, ALGORITHM);
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec);
            
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedText);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            return new String(decryptedBytes, "UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("解密API密钥失败", e);
        }
    }
    
    /**
     * 掩码处理API密钥，用于日志或显示
     * @param apiKey API密钥
     * @return 掩码后的API密钥（保留前4位和后4位）
     */
    public String maskApiKey(String apiKey) {
        if (apiKey == null || apiKey.length() <= 8) {
            return apiKey;
        }
        
        StringBuilder masked = new StringBuilder();
        masked.append(apiKey.substring(0, 4));
        for (int i = 4; i < apiKey.length() - 4; i++) {
            masked.append('*');
        }
        masked.append(apiKey.substring(apiKey.length() - 4));
        return masked.toString();
    }
}
